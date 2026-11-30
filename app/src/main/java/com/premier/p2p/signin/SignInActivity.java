package com.premier.p2p.signin;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.MainActivity;
import com.premier.p2p.R;
import com.premier.p2p.admin.AdminHomeActivity;
import com.premier.p2p.company.CompanyHome;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.nav_drawer.Main_Nav;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class SignInActivity extends AppCompatActivity {


    MyTextView txtSignin;
    EditText etxtUserCell, etxtPassword;
    //  TextView txt_forgotpassword,txt_register;


    //boolean variable to check user is logged in or not
    //initially it is false
    private boolean loggedIn = false;
    private ProgressDialog loading;

    ImageView signInBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        txtSignin = (MyTextView) findViewById(R.id.btnBankNext);
        etxtUserCell = (EditText) findViewById(R.id.usercell);
        etxtPassword = (EditText) findViewById(R.id.password);

        signInBack = (ImageView) findViewById(R.id.signinback);

        signInBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignInActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });


        txtSignin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                login(); //calling login method

            }
        });
    }



    private void login() {
        //Getting values from edit texts
        final String usercell = etxtUserCell.getText().toString().trim();
        final String password = etxtPassword.getText().toString().trim();


        //Checking usercell field/validation
        if (usercell.isEmpty()) {
            etxtUserCell.setError("Please enter usercell !");
            requestFocus(etxtUserCell);
        }


        //Checking password field/validation
        else if (password.length() < 4) {

            etxtPassword.setError("Password at least 4 character long !");
            requestFocus(etxtPassword);

        }

        //Checking password field/validation
        else if (password.isEmpty()) {
            etxtPassword.setError("Password can't be empty!");
            requestFocus(etxtPassword);
        }

        //showing progress dialog

        else {

        loading = new ProgressDialog(this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Login");
        loading.setMessage("Please wait....");
        loading.show();

        //Creating a string request
        StringRequest stringRequest = new StringRequest(Request.Method.POST, LoginConfig.LOGIN_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        //String res=response.trim();
                        Log.d("Response",""+response);
                        //If we are getting success from server
                        if (response.equalsIgnoreCase(LoginConfig.LOGIN_SUCCESS)) {
                            //Creating a shared preference
                            SharedPreferences sharedPreferences = SignInActivity.this.getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);

                            //Creating editor to store values to shared preferences
                            SharedPreferences.Editor editor = sharedPreferences.edit();

                            //Adding values to editor
                            editor.putBoolean(LoginConfig.LOGGEDIN_SHARED_PREF, true);
                            editor.putString(LoginConfig.CELL_SHARED_PREF, usercell);

                            //Saving values to editor
                            editor.commit();

                            loading.dismiss();
                            //Starting profile activity
                            Intent intent = new Intent(SignInActivity.this, Main_Nav.class);
                            startActivity(intent);

                        }

                        else if (response.equalsIgnoreCase(LoginConfig.LOGIN_ADMIN)) {

                            //Creating a shared preference
                            SharedPreferences sharedPreferences = SignInActivity.this.getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);

                            //Creating editor to store values to shared preferences
                            SharedPreferences.Editor editor = sharedPreferences.edit();

                            //Adding values to editor
                            editor.putBoolean(LoginConfig.LOGGEDIN_SHARED_PREF, true);
                            editor.putString(LoginConfig.CELL_SHARED_PREF, usercell);



                            //Saving values to editor
                            editor.commit();

                            //Saving values to editor
                            //editor.commit();

                            loading.dismiss();
                            //Starting profile activity
                            Intent intent = new Intent(SignInActivity.this, AdminHomeActivity.class);
                            startActivity(intent);

                        }


                        else if (response.equalsIgnoreCase(LoginConfig.LOGIN_COMPANY)) {
                            //Creating a shared preference
                             SharedPreferences sharedPreferences = SignInActivity.this.getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);

                            //Creating editor to store values to shared preferences
                            SharedPreferences.Editor editor = sharedPreferences.edit();

                            //Adding values to editor
                             editor.putBoolean(LoginConfig.LOGGEDIN_SHARED_PREF, true);
                             editor.putString(LoginConfig.CELL_SHARED_PREF, usercell);



                            //Saving values to editor
                            editor.commit();

                            loading.dismiss();
                            //Starting profile activity
                            Intent intent = new Intent(SignInActivity.this, CompanyHome.class);
                            startActivity(intent);

                        }



                        else {
                            //If the server response is not success
                            //Displaying an error message on toast
                            Toasty.error(SignInActivity.this, "Invalid user cell or password", Toast.LENGTH_LONG).show();
                            loading.dismiss();
                        }
                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //You can handle error here if you want

                        Toasty.error(SignInActivity.this, "There is an error !!!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                }) {

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                //Adding parameters to request
                params.put(LoginConfig.KEY_CELL, usercell);
                params.put(LoginConfig.KEY_PASSWORD, password);

                //returning parameter
                return params;
            }
        };

        //Adding the string request to the queue
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

}

    //for request focus
    private void requestFocus(View view) {
        if (view.requestFocus()) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

}
