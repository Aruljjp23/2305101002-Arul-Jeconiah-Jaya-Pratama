package com.example.modul4;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.content.Intent;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        Log.d(TAG, "onCreate called");
    }
    @Override
    protected void onStart(){
        super.onStart();
        Log.d(TAG, "OnStart called");
    }
    @Override
    protected void onResume(){
        super.onResume();
        Log.d(TAG, "OnResume called");
    }
    @Override
    protected void onPause(){
        super.onPause();
        Log.d(TAG, "OnPause called");
    }
    @Override
    protected void onStop(){
        super.onStop();
        Log.d(TAG, "OnStop called");
    }
    @Override
    protected void onDestroy(){
        super.onDestroy();
        Log.d(TAG, "OnDestroy called");
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item){
        int id = item.getItemId();
        if(id == R.id.menu_second_activity){
            Intent intent = new Intent(this, SecondActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_show_toast) {
            Toast.makeText(this, "Hello from MainActivity!", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.menu_exit) {
            finish(); // Menutup activity
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}