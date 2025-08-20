package com.example.coinvert
import com.example.coinvert.BuildConfig
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.example.coinvert.R
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale

data class PairConversionResponse(
    @SerializedName("result") val result: String,
    @SerializedName("base_code") val baseCode: String,
    @SerializedName("target_code") val targetCode: String,
    @SerializedName("conversion_rate") val conversionRate: Double,
    @SerializedName("conversion_result") val conversionResult: Double? = null,
    @SerializedName("error-type") val errorType: String? = null
)

interface ExchangeRateApiService {
    @GET("{apiKey}/pair/{baseCurrency}/{targetCurrency}/{amount}")
    suspend fun getPairConversion(
        @Path("apiKey") apiKey: String,
        @Path("baseCurrency") baseCurrency: String,
        @Path("targetCurrency") targetCurrency: String,
        @Path("amount") amount: Double
    ): Response<PairConversionResponse>
}

object RetrofitInstance {
    private const val BASE_URL = "https://v6.exchangerate-api.com/v6/"

    val api: ExchangeRateApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val clientBuilder = OkHttpClient.Builder()
        if (BuildConfig.DEBUG) {
            clientBuilder.addInterceptor(logging)
        }
        val client = clientBuilder.build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExchangeRateApiService::class.java)
    }
}

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerBase: Spinner
    private lateinit var spinnerTarget: Spinner
    private lateinit var etAmountToConvert: EditText
    private lateinit var tvConversionResult: TextView
    private lateinit var loadingIndicator: LinearLayout
    
    private var selectedBaseCurrency: String = "BRL"
    private var selectedTargetCurrency: String = "USD"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupSpinners()
        setupInputListener()

        if (etAmountToConvert.text.toString().isNotBlank()) {
            fetchConversionRate()
        }
    }

    private fun initializeViews() {
        spinnerBase = findViewById(R.id.spinnerBase)
        spinnerTarget = findViewById(R.id.spinnerTarget)
        etAmountToConvert = findViewById(R.id.etAmountToConvert)
        tvConversionResult = findViewById(R.id.tvConversionResult)
        loadingIndicator = findViewById(R.id.loadingIndicator)
    }

    private fun setupSpinners() {
        ArrayAdapter.createFromResource(
            this,
            R.array.currencies_base,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerBase.adapter = adapter
        }

        spinnerBase.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedBaseCurrency = parent?.getItemAtPosition(position).toString()
                fetchConversionRate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        ArrayAdapter.createFromResource(
            this,
            R.array.currencies_target,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerTarget.adapter = adapter
        }

        spinnerTarget.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedTargetCurrency = parent?.getItemAtPosition(position).toString()
                fetchConversionRate()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupInputListener() {
        etAmountToConvert.addTextChangedListener {
            fetchConversionRate()
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        
        return activeNetwork.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               activeNetwork.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun handleApiErrorType(errorType: String?): String {
        return when (errorType) {
            "unsupported-code" -> "Código de moeda não suportado"
            "malformed-request" -> "Requisição malformada"
            "invalid-key" -> "Chave da API inválida"
            "inactive-account" -> "Conta da API inativa"
            "quota-reached" -> "Limite de requisições atingido"
            else -> "Erro desconhecido: $errorType"
        }
    }

    private fun fetchConversionRate() {
        val amountString = etAmountToConvert.text.toString()

        if (selectedBaseCurrency == selectedTargetCurrency) {
            tvConversionResult.text = amountString
            return
        }

        if (amountString.isBlank()) {
            tvConversionResult.text = ""
            return
        }

        val amountToConvert = amountString.toDoubleOrNull()
        if (amountToConvert == null) {
            tvConversionResult.text = getString(R.string.error_invalid_amount)
            return
        }

        if (!isNetworkAvailable()) {
            tvConversionResult.text = "Sem conexão com a internet"
            return
        }

        loadingIndicator.visibility = View.VISIBLE
        tvConversionResult.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitInstance.api.getPairConversion(
                    BuildConfig.EXCHANGE_RATE_API_KEY,
                    selectedBaseCurrency,
                    selectedTargetCurrency,
                    amountToConvert
                )

                if (response.isSuccessful) {
                    val conversionData = response.body()
                    if (conversionData != null && conversionData.result == "success") {
                        val convertedAmount = conversionData.conversionResult
                            ?: (conversionData.conversionRate * amountToConvert)
                        tvConversionResult.text = String.format(Locale.US, "%.2f", convertedAmount)
                        Log.d("API_SUCCESS", "Rate: ${conversionData.conversionRate}, Converted: $convertedAmount")
                    } else if (conversionData?.result == "error") {
                        val errorMessage = handleApiErrorType(conversionData.errorType)
                        tvConversionResult.text = errorMessage
                        Log.e("API_ERROR_BODY", "API Error: ${conversionData.errorType}")
                    } else {
                        tvConversionResult.text = getString(R.string.error_api_failed, conversionData?.result ?: "Unknown")
                        Log.e("API_ERROR_BODY", "API Error: ${conversionData?.result}")
                    }
                } else {
                    tvConversionResult.text = getString(R.string.error_api_code, response.code())
                    Log.e("API_ERROR_RESPONSE", "API Error Code: ${response.code()} Message: ${response.message()}")
                }

            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is UnknownHostException -> "Servidor não encontrado"
                    is SocketTimeoutException -> "Timeout da conexão"
                    else -> getString(R.string.error_fetching_data)
                }
                tvConversionResult.text = errorMessage
                Log.e("EXCEPTION_HANDLER", "Exception: ${e.message}", e)
                Toast.makeText(this@MainActivity, errorMessage, Toast.LENGTH_SHORT).show()
            } finally {
                loadingIndicator.visibility = View.GONE
                tvConversionResult.visibility = View.VISIBLE
            }
        }
    }
}

