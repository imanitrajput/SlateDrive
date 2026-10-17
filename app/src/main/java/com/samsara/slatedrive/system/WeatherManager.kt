package com.samsara.slatedrive.system

import android.content.Context
import android.location.Location
import android.util.Log
import com.samsara.slatedrive.data.model.TemperatureUnit
import com.samsara.slatedrive.data.model.WeatherCondition
import com.samsara.slatedrive.data.model.WeatherData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import kotlin.math.roundToInt

class WeatherManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val tag = "WeatherManager"

    private var temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS
    private var rawTempC: Int = 22
    private var rawMinC: Int? = 15
    private var rawMaxC: Int? = 26
    private var rawPrecipProb: Int? = null
    private var rawCondition: WeatherCondition = WeatherCondition.CLEAR_DAY
    private var rawConditionLabel: String = "Clear skies"
    private var isLiveWeather: Boolean = false

    private val _weather = MutableStateFlow(getDefaultWeather())
    val weather: StateFlow<WeatherData> = _weather.asStateFlow()

    private var pollJob: Job? = null
    private var lastKnownLocation: Location? = null
    private var lastFetchTimeMs = 0L

    fun setTemperatureUnit(unit: TemperatureUnit) {
        if (temperatureUnit != unit) {
            temperatureUnit = unit
            updatePublishedWeather()
        }
    }

    fun start() {
        if (pollJob != null) return

        pollJob = scope.launch(Dispatchers.IO) {
            while (isActive) {
                tryFetchLiveWeather()
                // Fetch every 15 minutes, or on location update
                delay(15 * 60 * 1000L)
            }
        }
    }

    fun stop() {
        pollJob?.cancel()
        pollJob = null
    }

    fun onLocationUpdated(location: Location?) {
        if (location == null) return
        val prev = lastKnownLocation
        lastKnownLocation = location

        val distanceChanged = prev == null || prev.distanceTo(location) > 5000f // 5km
        val timePassed = System.currentTimeMillis() - lastFetchTimeMs > 5 * 60 * 1000L // 5 mins

        if (distanceChanged && timePassed) {
            scope.launch(Dispatchers.IO) {
                tryFetchLiveWeather()
            }
        }
    }

    private suspend fun tryFetchLiveWeather() {
        val loc = lastKnownLocation
        val lat = loc?.latitude ?: -33.8688 // Fallback latitude if not locked
        val lon = loc?.longitude ?: 151.2093 // Fallback longitude

        try {
            val urlString = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max&timezone=auto"
            val url = URL(urlString)
            val connection = withContext(Dispatchers.IO) {
                url.openConnection() as HttpURLConnection
            }
            connection.connectTimeout = 4000
            connection.readTimeout = 4000
            connection.requestMethod = "GET"

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()

                val root = JSONObject(response)
                val current = root.getJSONObject("current")
                val tempC = current.getDouble("temperature_2m").roundToInt()
                val code = current.getInt("weather_code")

                var minC: Int? = null
                var maxC: Int? = null
                var precipProb: Int? = null

                if (root.has("daily")) {
                    val daily = root.getJSONObject("daily")
                    if (daily.has("temperature_2m_min")) {
                        val arr = daily.getJSONArray("temperature_2m_min")
                        if (arr.length() > 0 && !arr.isNull(0)) {
                            minC = arr.getDouble(0).roundToInt()
                        }
                    }
                    if (daily.has("temperature_2m_max")) {
                        val arr = daily.getJSONArray("temperature_2m_max")
                        if (arr.length() > 0 && !arr.isNull(0)) {
                            maxC = arr.getDouble(0).roundToInt()
                        }
                    }
                    if (daily.has("precipitation_probability_max")) {
                        val arr = daily.getJSONArray("precipitation_probability_max")
                        if (arr.length() > 0 && !arr.isNull(0)) {
                            precipProb = arr.getInt(0)
                        }
                    }
                }

                val isNight = isNightTime()
                val (cond, label) = parseWmoWeatherCode(code, isNight)

                rawTempC = tempC
                rawMinC = minC
                rawMaxC = maxC
                rawPrecipProb = precipProb
                rawCondition = cond
                rawConditionLabel = label
                isLiveWeather = true

                updatePublishedWeather()
                lastFetchTimeMs = System.currentTimeMillis()
                Log.d(tag, "Weather updated: $tempC°C (Min: $minC, Max: $maxC, Precip: $precipProb%), $label")
            } else {
                Log.w(tag, "Weather fetch returned code ${connection.responseCode}")
            }
            connection.disconnect()
        } catch (e: Exception) {
            Log.d(tag, "Offline weather fallback used: ${e.message}")
            if (!_weather.value.isLive) {
                _weather.value = getDefaultWeather()
            }
        }
    }

    private fun updatePublishedWeather() {
        val isFahr = temperatureUnit == TemperatureUnit.FAHRENHEIT
        val currentTemp = if (isFahr) toFahrenheit(rawTempC) else rawTempC
        val minTemp = rawMinC?.let { if (isFahr) toFahrenheit(it) else it }
        val maxTemp = rawMaxC?.let { if (isFahr) toFahrenheit(it) else it }

        _weather.value = WeatherData(
            temperature = currentTemp,
            minTemperature = minTemp,
            maxTemperature = maxTemp,
            unit = temperatureUnit.unitSymbol,
            precipitationProbability = rawPrecipProb,
            condition = rawCondition,
            conditionLabel = rawConditionLabel,
            locationName = if (lastKnownLocation != null) "Current GPS" else "Local",
            isLive = isLiveWeather
        )
    }

    private fun toFahrenheit(celsius: Int): Int {
        return (celsius * 9.0 / 5.0 + 32.0).roundToInt()
    }

    private fun getDefaultWeather(): WeatherData {
        val isNight = isNightTime()
        val isFahr = temperatureUnit == TemperatureUnit.FAHRENHEIT
        val baseC = if (isNight) 18 else 22
        val minC = if (isNight) 14 else 17
        val maxC = if (isNight) 22 else 27

        return WeatherData(
            temperature = if (isFahr) toFahrenheit(baseC) else baseC,
            minTemperature = if (isFahr) toFahrenheit(minC) else minC,
            maxTemperature = if (isFahr) toFahrenheit(maxC) else maxC,
            unit = temperatureUnit.unitSymbol,
            precipitationProbability = 10,
            condition = if (isNight) WeatherCondition.CLEAR_NIGHT else WeatherCondition.CLEAR_DAY,
            conditionLabel = if (isNight) "Clear night" else "Sunny • Clear",
            locationName = "Local",
            isLive = false
        )
    }

    private fun isNightTime(): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return hour < 6 || hour >= 19
    }

    private fun parseWmoWeatherCode(code: Int, isNight: Boolean): Pair<WeatherCondition, String> {
        return when (code) {
            0 -> if (isNight) WeatherCondition.CLEAR_NIGHT to "Clear night" else WeatherCondition.CLEAR_DAY to "Sunny • Clear"
            1 -> if (isNight) WeatherCondition.CLEAR_NIGHT to "Mainly clear" else WeatherCondition.CLEAR_DAY to "Mainly sunny"
            2 -> WeatherCondition.PARTLY_CLOUDY to "Partly cloudy"
            3 -> WeatherCondition.CLOUDY to "Overcast"
            45, 48 -> WeatherCondition.FOG to "Foggy"
            51, 53, 55 -> WeatherCondition.RAIN to "Light drizzle"
            56, 57 -> WeatherCondition.RAIN to "Freezing drizzle"
            61, 63, 65 -> WeatherCondition.RAIN to "Rain"
            66, 67 -> WeatherCondition.RAIN to "Freezing rain"
            71, 73, 75, 77 -> WeatherCondition.SNOW to "Snow fall"
            80, 81, 82 -> WeatherCondition.RAIN to "Rain showers"
            85, 86 -> WeatherCondition.SNOW to "Snow showers"
            95, 96, 99 -> WeatherCondition.THUNDERSTORM to "Thunderstorm"
            else -> WeatherCondition.PARTLY_CLOUDY to "Clear skies"
        }
    }
}
