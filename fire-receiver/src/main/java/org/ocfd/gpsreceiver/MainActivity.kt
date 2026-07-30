package org.ocfd.gpsreceiver
import android.content.*
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.ocfd.gpsreceiver.databinding.ActivityMainBinding
class MainActivity:AppCompatActivity(){
 private lateinit var b:ActivityMainBinding
 private val r=object:BroadcastReceiver(){override fun onReceive(c:Context?,i:Intent?){b.status.text=i?.getStringExtra("status")?:"Waiting…"}}
 override fun onCreate(s:Bundle?){super.onCreate(s);b=ActivityMainBinding.inflate(layoutInflater);setContentView(b.root);b.title.text="Fire Tablet GPS Receiver";b.help.text="Developer Options → Select mock location app → GPS Receiver. Keep the tablet connected only to the Pixel hotspot. Then start this service and test Google Maps before IAmResponding.";b.startButton.setOnClickListener{startForegroundService(Intent(this,GpsReceiveService::class.java));b.status.text="Waiting for Pixel GPS broadcasts…"};b.stopButton.setOnClickListener{stopService(Intent(this,GpsReceiveService::class.java));getSharedPreferences(GpsReceiveService.PREFS,MODE_PRIVATE).edit().putBoolean(GpsReceiveService.KEY_ENABLED,false).apply();b.status.text="Stopped"};b.settingsButton.text="Open Developer Options";b.settingsButton.setOnClickListener{try{startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))}catch(_:Exception){startActivity(Intent(Settings.ACTION_SETTINGS))}}}
 override fun onStart(){super.onStart();ContextCompat.registerReceiver(this,r,IntentFilter("org.ocfd.gpsreceiver.UPDATE"),ContextCompat.RECEIVER_NOT_EXPORTED)}
 override fun onStop(){unregisterReceiver(r);super.onStop()}
}
