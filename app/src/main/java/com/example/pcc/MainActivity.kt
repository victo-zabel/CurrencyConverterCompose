package com.example.pcc

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pcc.ui.theme.PCCTheme
import com.google.gson.Gson
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.http.Path


private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "currency_rates")
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PCCTheme {
                Main()
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Preview
@Composable
fun Main() {

    val historyList = remember {
        mutableStateListOf<ConversionHistory>()
    }

    val context = LocalContext.current

    val viewModel: ConvertViewModel = remember {
        val api = RetrofitClient.instance
        val dataStore = context.dataStore
        val repo = CurrencyRepo(api, dataStore)
        ConvertViewModel(repo)
    }

    val ratesState by viewModel.ratesState.collectAsState()

    var expanded by remember { mutableStateOf(false) }
    var expanded1 by remember { mutableStateOf(false) }
    var currentFrom by remember { mutableStateOf("RUB") }
    var currentTo by remember { mutableStateOf("GEL") }
    var amountFrom by remember { mutableStateOf("0.00") }

    val amountTo = remember(amountFrom, currentFrom, currentTo, ratesState) {
        val rates = ratesState
        if (rates != null && amountFrom.isNotEmpty()) {
            val amount = amountFrom.toDoubleOrNull() ?: 0.0
            val result = viewModel.convert(amount, currentFrom, currentTo)
            String.format("%.2f", result)
        } else {
            "0.00"
        }
    }

if (ratesState == null){
    Column(Modifier.fillMaxSize().background(
        Brush.verticalGradient(
            colors = listOf(Color(0xFFE3F2FD), Color.White)
        )), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Загрузка курсов...")
        return
    }
}
    Column(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(
            colors = listOf(Color(0xFFE3F2FD), Color.White)
        )), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Конвертатор валют", Modifier.padding(20.dp), fontSize = 25.sp, textAlign = TextAlign.Center)
        Text("$currentFrom to $currentTo", Modifier.padding(20.dp), fontSize = 20.sp, textAlign = TextAlign.Center)

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = amountFrom,
                onValueChange = {newValue ->
                    if (newValue.isEmpty() || newValue.toDoubleOrNull() != null || newValue == ".") {
                        amountFrom = newValue
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            Box() {
                IconButton(onClick = {expanded = true}) {
                    Icon(Icons.Default.KeyboardArrowDown, "Показать меню")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }) {
                    listOf("RUB", "GEL", "USD", "EUR").forEach { currency ->
                        DropdownMenuItem(text = {Text(currency)},
                            onClick = {currentFrom = currency
                                expanded = false}
                        )
                    }

                }
            }
            Text(currentFrom)
        }
        Button(onClick = {
            val temp = currentFrom
            currentFrom = currentTo
            currentTo = temp
        }) {
            Image(painter = painterResource(R.drawable.back_and_forth), "Обмен")
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = amountTo, onValueChange = {}, readOnly = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true)
            Box() {
                IconButton(onClick = { expanded1 = true }) {
                    Icon(Icons.Default.KeyboardArrowDown, "Показать меню")
                }
                DropdownMenu(
                    expanded = expanded1,
                    onDismissRequest = { expanded1 = false }) {
                    listOf("RUB", "GEL", "USD", "EUR").forEach { currency ->
                        DropdownMenuItem(
                            text = { Text(currency) },
                            onClick = {
                                currentTo = currency
                                expanded1 = false
                            }
                        )
                    }
                }
            }
            Text(currentTo)
        }

        Spacer(Modifier.padding(16.dp))

        Text(
            "Последние конверсии",
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LaunchedEffect(amountFrom, currentFrom, currentTo) {
            if (amountFrom.isBlank() || amountFrom == ".") return@LaunchedEffect

            delay(1500)

            val newEntry = ConversionHistory(currentFrom, currentTo, amountFrom, amountTo)
            if (historyList.firstOrNull() != newEntry && amountFrom != "0.00") {
                historyList.add(0, newEntry)
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(historyList.take(5)) {
                item ->
                Card(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.amountFrom} ${item.from}")
                        Text("->")
                        Text("${item.amountTo} ${item.to}")
                    }
                }
            }
        }

    }
}

object RetrofitClient {
    private const val BASE_URL = "https://v6.exchangerate-api.com"

    val instance: CurrencyAPIService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CurrencyAPIService::class.java)
    }
}

interface CurrencyAPIService{
    @GET("v6/{apiKey}/latest/{baseCurrency}")
    suspend fun getLatestRate(
        @Path("apiKey") apiKey: String,
        @Path("baseCurrency") baseCurrency: String
    ) : Rate
}

data class Rate(
    val result: String,
    @SerializedName("base_code")
    val base_code: String,
    @SerializedName("conversion_rates")
    val rates: Map<String, Double>
)

data class ConversionHistory(
    val from: String,
    val to: String,
    val amountFrom: String,
    val amountTo: String
)

object DataStoreKeys {
    val RATES_JSON = stringPreferencesKey("rates_json")
    val LAST_UPDATED = longPreferencesKey("last_updated")
}

class CurrencyRepo(private val api: CurrencyAPIService,
    private val dataStore: DataStore<Preferences>) {

    suspend fun saveRates(rates: Rate) {
        dataStore.edit { prefences ->
            prefences[DataStoreKeys.RATES_JSON] = Gson().toJson(rates)

            prefences[DataStoreKeys.LAST_UPDATED] = System.currentTimeMillis()
        }
    }

    suspend fun loadRates(): Rate? {
        val json = dataStore.data.map { it[DataStoreKeys.RATES_JSON] }.firstOrNull()
        return if (json != null) {
            Gson().fromJson(json, Rate::class.java)
        } else {
            null
        }
    }

    suspend fun isDataNew(): Boolean {
        val lastUpdated = dataStore.data.map { it[DataStoreKeys.LAST_UPDATED] }.firstOrNull()
        return if (lastUpdated != null) {
            val currentTime = System.currentTimeMillis()
            (currentTime - lastUpdated) > 24 * 60 * 60 * 1000
        } else {
            true
        }
    }

    suspend fun getRates(): Rate {
        if (!isDataNew()) {
            val cached = loadRates()
            if (cached != null) {
                return cached
            }
        }

        try {
            val apiResponse = api.getLatestRate(
                apiKey = "9ae293a17ea616cf2b421d43",
                baseCurrency = "USD"
            )
            saveRates(apiResponse)

            return apiResponse
        } catch (e: Exception) {
            val cached = loadRates()
            if (cached != null) {
                return cached
            } else {
                throw e
            }
        }
    }
}

class ConvertViewModel(private val repo: CurrencyRepo) : ViewModel() {
    private val _ratesState = MutableStateFlow<Rate?>(null)
    val ratesState = _ratesState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        loadRates()
    }

    fun loadRates() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repo.getRates()
                Log.d("CV", "Rates loaded: ${result.rates?.size ?: "NULL"} currencies")
                _ratesState.value = result
            } catch (e: Exception) {
                Log.e("CV", "Loading failed", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun convert(amount: Double, from: String, to: String): Double {
        val rates = _ratesState.value?.rates ?: return 0.0.also { Log.e("CV", "Rates are null") }
        val fromRate = rates[from] ?: return 0.0.also { Log.e("CV", "From currency $from not found") }
        val toRate = rates[to] ?: return 0.0.also { Log.e("CV", "To currency $to not found") }
        return amount / fromRate * toRate
    }
}


