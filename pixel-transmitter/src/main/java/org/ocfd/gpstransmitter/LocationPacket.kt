package org.ocfd.gpstransmitter
import android.location.Location
import org.json.JSONObject
fun Location.toPacket(): ByteArray = JSONObject().apply {
 put("v",1); put("lat",latitude); put("lon",longitude); put("alt",if(hasAltitude()) altitude else JSONObject.NULL)
 put("accuracy",if(hasAccuracy()) accuracy else JSONObject.NULL); put("speed",if(hasSpeed()) speed else JSONObject.NULL)
 put("bearing",if(hasBearing()) bearing else JSONObject.NULL); put("time",time); put("elapsedNanos",elapsedRealtimeNanos)
}.toString().toByteArray(Charsets.UTF_8)
