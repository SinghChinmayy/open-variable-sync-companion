package me.chinmaysingh.companion

import android.os.Bundle
import android.widget.*
import android.text.InputType
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.openwearables.health.sdk.OpenWearablesHealthSDK
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {
 private lateinit var sdk: OpenWearablesHealthSDK
 private lateinit var status: TextView
 private var busy = false
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  sdk = OpenWearablesHealthSDK.initialize(applicationContext)
  sdk.setActivity(this)
  val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32,64,32,48) }
  setContentView(ScrollView(this).apply { addView(layout) })
  fun label(s: String) = TextView(this).apply { text = s; setPadding(0,16,0,16); layout.addView(this) }
  fun field(h: String, secret: Boolean = false) = EditText(this).apply { hint = h; isSingleLine = true; if(secret) { inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD; isSaveEnabled = false }; layout.addView(this) }
  fun button(s: String, action: suspend () -> Unit) { layout.addView(Button(this).apply { text = s; setOnClickListener { if(!busy) lifecycleScope.launch { busy = true; try { action() } catch(e: CancellationException) { throw e } catch(e: Exception) { status.text = "Action failed. Check connection, credentials and permissions, then retry." } finally { busy = false } } } }) }
  label("Open Variable\nSync Companion").textSize = 28f
  label("Independent companion for Open Wearables. Reads permitted Health Connect records and sends them only to your configured server. No analytics. Coverage and history depend on the SDK, device and permissions. Disconnect stops sync; it does not delete data already on your server.")
  val host = field("Server URL (https://…)")
  val user = field("Open Wearables user ID")
  val key = field("Server API key", true)
  status = label(if(sdk.isSessionValid()) "Connected. Grant permissions or start sync." else "Not connected")
  button("Connect") {
   check(!sdk.isSessionValid()) { "Disconnect first" }
   val uri = java.net.URI(host.text.toString().trim())
   require(uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.userInfo == null && uri.query == null && uri.fragment == null)
   require(user.text.isNotBlank() && key.text.isNotBlank())
   sdk.configure(uri.toString().trimEnd('/'))
   check(sdk.setProvider("google"))
   sdk.signIn(user.text.toString().trim(), null, null, key.text.toString().trim())
   key.text.clear()
   status.text = "Credentials saved. Grant health access next."
  }
  button("Grant health access") {
   check(sdk.isSessionValid())
   val granted = sdk.requestAuthorization(listOf("steps", "distanceWalkingRunning", "distanceCycling", "flightsClimbed", "activeEnergy", "basalEnergy", "heartRate", "restingHeartRate", "heartRateVariabilitySDNN", "vo2Max", "oxygenSaturation", "respiratoryRate", "bodyMass", "height", "bodyFatPercentage", "leanBodyMass", "bodyTemperature", "bloodGlucose", "bloodPressure", "food", "water", "sleep", "workout"))
   status.text = if(granted) "Health access granted. Ready to sync." else "Access incomplete. Review Health Connect permissions."
  }
  button("Start sync") { check(sdk.isSessionValid()); sdk.startBackgroundSync(); status.text = "Sync enabled. Android schedules background work." }
  button("Refresh sync status") { status.text = sdk.getSyncStatus().toString() }
  button("Pause sync") { sdk.stopBackgroundSync(); status.text = "Sync paused" }
  button("Disconnect") { sdk.stopBackgroundSync(); sdk.signOut(); status.text = "Disconnected" }
 }
 override fun onDestroy() { sdk.setActivity(null); super.onDestroy() }
}
