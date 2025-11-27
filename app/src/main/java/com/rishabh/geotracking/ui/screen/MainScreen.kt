package com.rishabh.geotracking.ui.screen


import android.app.Activity
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rishabh.geotracking.vm.MainViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority
import com.rishabh.geotracking.SmartGeoApplication
import com.rishabh.geotracking.location.LocationForegroundService
import com.rishabh.geotracking.sync.SyncWorker

@Composable
fun MainScreen(vm: MainViewModel) {
    val state by vm.uiState.collectAsState()
    val ctx = LocalContext.current
    val activity = ctx as Activity


    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Smart Geo Tracker", style = MaterialTheme.typography.h5)
        Text("Latitude: ${state.latitude ?: "—"}")
        Text("Longitude: ${state.longitude ?: "—"}")
        Text("Unsynced locations: ${state.unsyncedCount}")
        Text("Last sync: ${state.lastSync ?: "Never"}")
        Text("Battery: ${state.batteryPercent}%")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (isLocationEnabled(ctx)){
                    val intent = Intent(ctx, LocationForegroundService::class.java)
                    ContextCompat.startForegroundService(ctx, intent)
                }else{
                    enableLocation(activity, ctx)
                }

            }) { Text("Start Tracking") }

            Button(onClick = {
                val intent = Intent(ctx, LocationForegroundService::class.java)
                ctx.stopService(intent)
            }) { Text("Stop Tracking") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.manualSync() }) { Text("Sync Now") }
            Button(onClick = {
                SmartGeoApplication().schedulePeriodicSync()
                // schedule periodic sync using WorkManager if needed
            }) { Text("Schedule Sync") }
        }
    }


}

fun enableLocation(activity: Activity, ctx: Context) {
    val request = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY, 1000
    ).build()

    val settingsRequest = LocationSettingsRequest.Builder()
        .addLocationRequest(request)
        .setAlwaysShow(true)
        .build()

    val client = LocationServices.getSettingsClient(activity)

    client.checkLocationSettings(settingsRequest)
        .addOnSuccessListener {
            // Location is already ON
            val intent = Intent(ctx, LocationForegroundService::class.java)
            ContextCompat.startForegroundService(ctx, intent)
        }
        .addOnFailureListener { e ->
            if (e is ResolvableApiException) {
                e.startResolutionForResult(activity, 999)  // 999 = request code
            }
        }
}


fun isLocationEnabled(context: Context): Boolean {
    val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
}

fun schedulePeriodicSync(applicationContext: Context) {
    val workRequest = androidx.work.PeriodicWorkRequestBuilder<SyncWorker>(
        15, java.util.concurrent.TimeUnit.MINUTES
    )
        .setBackoffCriteria(
            androidx.work.BackoffPolicy.EXPONENTIAL,
            10, java.util.concurrent.TimeUnit.SECONDS
        )
        .build()

    androidx.work.WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
        "sync_worker",
        androidx.work.ExistingPeriodicWorkPolicy.KEEP,
        workRequest
    )
}

