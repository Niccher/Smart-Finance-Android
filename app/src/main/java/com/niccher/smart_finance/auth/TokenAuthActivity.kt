package com.niccher.smart_finance.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.niccher.smart_finance.MainActivity
import com.niccher.smart_finance.R
import com.niccher.smart_finance.api.AuthApiService
import com.niccher.smart_finance.constants.Constants
import com.niccher.smart_finance.helpers.AppPrefs
import com.niccher.smart_finance.helpers.DeviceFingerprint
import com.niccher.smart_finance.helpers.ServiceGenerator
import com.niccher.smart_finance.models.UserAuthModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Links the handset automatically via the web-generated QR code.
 * On success, immediately registers a device fingerprint so uploads have a valid varDevId.
 */
class TokenAuthActivity : AppCompatActivity() {

    private lateinit var btnScanQr: Button
    private lateinit var pbLoading: ProgressBar
    private lateinit var tvStatus: TextView

    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            processScannedQr(result.contents.trim())
        } else {
            setLoading(false)
            Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_token_auth)

        btnScanQr = findViewById(R.id.btn_scan_qr)
        pbLoading = findViewById(R.id.pb_loading)
        tvStatus = findViewById(R.id.tv_status)

        btnScanQr.setOnClickListener {
            startScan()
        }

        // Automatically launch camera QR scanner when the screen opens
        if (savedInstanceState == null) {
            startScan()
        }
    }

    private fun startScan() {
        val options = ScanOptions().apply {
            setPrompt("Scan QR Code from WebApp Dashboard")
            setBeepEnabled(true)
            // false = respect the activity's screenOrientation (portrait set in Manifest)
            setOrientationLocked(false)
            setBarcodeImageEnabled(false)
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
        }
        barcodeLauncher.launch(options)
    }

    private fun setLoading(isLoading: Boolean, message: String? = null) {
        btnScanQr.isEnabled = !isLoading
        pbLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (message != null) {
            tvStatus.text = message
            tvStatus.visibility = View.VISIBLE
        } else {
            tvStatus.visibility = View.GONE
        }
    }

    private fun processScannedQr(scanned: String) {
        var token = scanned
        var url: String? = null

        try {
            if (scanned.startsWith("{") && scanned.endsWith("}")) {
                val jsonObj = org.json.JSONObject(scanned)
                if (jsonObj.has("url")) {
                    url = jsonObj.getString("url")
                } else if (jsonObj.has("server_url")) {
                    url = jsonObj.getString("server_url")
                }
                if (jsonObj.has("token")) {
                    token = jsonObj.getString("token")
                }
            } else if (scanned.startsWith("http://") || scanned.startsWith("https://")) {
                val uri = android.net.Uri.parse(scanned)
                val paramToken = uri.getQueryParameter("token")
                if (!paramToken.isNullOrEmpty()) {
                    token = paramToken
                    val portStr = if (uri.port != -1) ":${uri.port}" else ""
                    url = "${uri.scheme}://${uri.host}$portStr/"
                } else {
                    url = scanned
                }
            }
        } catch (e: Exception) {
            Log.e(Constants.TAGGED, "Error parsing QR code: ${e.message}")
        }

        if (!url.isNullOrEmpty()) {
            var formattedUrl = url.trim()
            if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
                formattedUrl = "https://$formattedUrl"
            }
            if (!formattedUrl.endsWith("/")) {
                formattedUrl += "/"
            }
            AppPrefs.setBackendUrl(this, formattedUrl)
            Toast.makeText(this, "Server URL configured: $formattedUrl", Toast.LENGTH_SHORT).show()
        }

        verifyToken(token)
    }

    private fun verifyToken(token: String) {
        setLoading(true, "Verifying pairing token…")

        val map = HashMap<String, String>()
        map["token"] = token

        val service = ServiceGenerator.createService(AuthApiService::class.java, this)
        service.verifyToken(map).enqueue(object : Callback<UserAuthModel> {
            override fun onResponse(call: Call<UserAuthModel>, response: Response<UserAuthModel>) {
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.status == "1") {
                        // Save session first
                        getSharedPreferences(Constants.SHARED_AUTH_LOGIN, MODE_PRIVATE).edit().apply {
                            putString("status", body.status)
                            putString("message", body.message)
                            putString("time", body.time)
                            putString("userid", body.userid)
                            putString("uuId", token)
                            putString("token", token)
                            putString("user_name", body.user_name)
                            putString("user_email", body.user_email)
                            apply()
                        }

                        Log.i(Constants.TAGGED, "Token verified — registering device fingerprint")
                        setLoading(true, "Registering device…")

                        // Register device fingerprint
                        DeviceFingerprint.register(this@TokenAuthActivity) { ok, message ->
                            setLoading(false)
                            Log.i(Constants.TAGGED, "TokenAuth device register ok=$ok msg=$message")
                            if (ok) {
                                Toast.makeText(
                                    this@TokenAuthActivity,
                                    "Device linked successfully!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                goToMain()
                            } else {
                                Toast.makeText(
                                    this@TokenAuthActivity,
                                    "Linked, but device register failed: $message",
                                    Toast.LENGTH_LONG
                                ).show()
                                goToMain()
                            }
                        }
                    } else {
                        setLoading(false)
                        Toast.makeText(this@TokenAuthActivity, body.message, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    setLoading(false)
                    Toast.makeText(
                        this@TokenAuthActivity,
                        "Server error: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<UserAuthModel>, t: Throwable) {
                setLoading(false)
                Toast.makeText(
                    this@TokenAuthActivity,
                    "Network Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun goToMain() {
        startActivity(
            Intent(this@TokenAuthActivity, MainActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_NEW_TASK
                )
            }
        )
        finish()
    }
}
