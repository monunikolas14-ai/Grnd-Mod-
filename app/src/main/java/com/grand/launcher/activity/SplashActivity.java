package com.grand.launcher.activity;


import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.database.DatabaseReference;
import com.grand.game.R;

import com.grand.launcher.other.Lists;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SplashActivity extends AppCompatActivity{

	private static final int STORAGE_PERMISSION_REQUEST = 1000;
	private static final int MANAGE_STORAGE_REQUEST = 1001;
	DatabaseReference databaseServers;










	protected void onCreate(Bundle savedInstanceState)
	{
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_splash);

		Lists.slist = new ArrayList<>();
		Lists.nlist = new ArrayList<>();

		Retrofit retrofit = new Retrofit.Builder()
				.baseUrl("http://vbd.fdv.dd/")
				.addConverterFactory(GsonConverterFactory.create())
				.build();
















		requestRequiredPermissions();
	}

	@Override
	public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
		if (requestCode == STORAGE_PERMISSION_REQUEST && hasRequiredPermissions()) {
			startLauncher();
		}
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		if (requestCode == MANAGE_STORAGE_REQUEST && hasRequiredPermissions()) {
			startLauncher();
		}
	}

	private void requestRequiredPermissions() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
				&& !Environment.isExternalStorageManager()) {
			Intent intent = new Intent(
					Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
					Uri.parse("package:" + getPackageName()));
			startActivityForResult(intent, MANAGE_STORAGE_REQUEST);
			return;
		}

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
			if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_DENIED
					|| (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q
					&& (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED
					|| checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED))) {
				requestPermissions(new String[]{
						Manifest.permission.READ_EXTERNAL_STORAGE,
						Manifest.permission.WRITE_EXTERNAL_STORAGE,
						Manifest.permission.RECORD_AUDIO
				}, STORAGE_PERMISSION_REQUEST);
				return;
			}
		}

		startTimer();
	}

	private boolean hasRequiredPermissions() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
				&& !Environment.isExternalStorageManager()) {
			return false;
		}

		return Build.VERSION.SDK_INT < Build.VERSION_CODES.M
				|| (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
				&& (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q
				|| (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
				&& checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)));
	}

	private void startLauncher()
	{
		startActivity(new Intent(this, AuthActivit.class));
		NotificationCompat.Builder builder =
				new NotificationCompat.Builder(SplashActivity.this)
						.setSmallIcon(R.drawable.logo_splash)
						.setContentTitle(" ")
						.setContentText(" ")
						.setPriority(NotificationCompat.PRIORITY_DEFAULT);

		NotificationManagerCompat notificationManager =
				NotificationManagerCompat.from(SplashActivity.this);

		finish();
	}

	public static boolean isOnline(Context context)
	{
		ConnectivityManager cm =
				(ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo netInfo = cm.getActiveNetworkInfo();
		if (netInfo != null && netInfo.isConnectedOrConnecting())
		{
			return true;
		}
		return false;
	}

	private void startTimer()
	{
		Timer t = new Timer();
		t.schedule(new TimerTask(){
			@Override
			public void run() {
				startLauncher();
			}
		}, 1000L);
	}
}