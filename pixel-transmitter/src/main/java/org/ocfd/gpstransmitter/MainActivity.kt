package org.ocfd.gpstransmitter
import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import org.ocfd.gpstransmitter.databinding.ActivityMainBinding
class MainActivity:AppCompatActivity(){
 private lateinit var b:ActivityMainBinding
 override fun onCreate(s:Bundle?){super.onCreate(s);b=ActivityMainBinding.inflate(layoutInflater);setContentView(b.root);b.title.text="Pixel GPS Transmitter";b.help.text="Turn on the Pixel's native Wi‑Fi hotspot. This app broadcasts GPS once per second to every device connected to that hotspot. Keep the app unrestricted under Battery settings.";b.startButton.setOnClickListener{start()};b.stopButton.setOnClickListener{stopService(Intent(this,GpsTransmitService::class.java));getSharedPreferences(GpsTransmitService.PREFS,MODE_PRIVATE).edit().putBoolean(GpsTransmitService.KEY_ENABLED,false).apply();refresh()};b.settingsButton.text="Open hotspot settings";b.settingsButton.setOnClickListener{startActivity(Intent(Settings.ACTION_TETHER_SETTINGS))};ask();refresh()}
 private fun ask(){val p=mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION);if(android.os.Build.VERSION.SDK_INT>=33)p+=Manifest.permission.POST_NOTIFICATIONS;if(p.any{ActivityCompat.checkSelfPermission(this,it)!=PackageManager.PERMISSION_GRANTED})ActivityCompat.requestPermissions(this,p.toTypedArray(),7)}
 private fun start(){if(ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){ask();return};startForegroundService(Intent(this,GpsTransmitService::class.java));refresh()}
 private fun refresh(){b.status.text=if(getSharedPreferences(GpsTransmitService.PREFS,MODE_PRIVATE).getBoolean(GpsTransmitService.KEY_ENABLED,false))"Status: enabled
UDP port: 42424" else "Status: stopped"}
}
