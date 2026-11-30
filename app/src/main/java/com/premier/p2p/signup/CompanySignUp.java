package com.premier.p2p.signup;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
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
import com.premier.p2p.db_config.SignUpConfig;
import com.premier.p2p.signin.SignInActivity;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyEditText;
import customfonts.MyTextView;

public class CompanySignUp extends AppCompatActivity {

    private ProgressDialog loading;
    ImageView signUpBack;
    public static final String COMPANY_SIGNUP_URL = "http://android.cseiiuc.cf/p2p/company_signup.php";

    MyEditText txtCompanyName,txtTradeLicense,txtCell,txtEmail,txtAddress,txtPassword;

    MyTextView txtSignUp;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_sign_up);

        txtCompanyName=(MyEditText)findViewById(R.id.company_name);
        txtAddress=(MyEditText)findViewById(R.id.txt_address);
        txtTradeLicense=(MyEditText)findViewById(R.id.txt_trade_license);
        txtCell=(MyEditText)findViewById(R.id.cell);
        txtEmail=(MyEditText)findViewById(R.id.email);
        txtPassword=(MyEditText)findViewById(R.id.txt_password);

        txtSignUp=(MyTextView) findViewById(R.id.btnSignUP);

        signUpBack = (ImageView) findViewById(R.id.signupback);



        signUpBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CompanySignUp.this, MainActivity.class);
                startActivity(intent);
            }
        });

        txtSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                signup();

            }
        });



    }



    private void signup() {
        //Getting values from edit texts
        final String company_name = txtCompanyName.getText().toString().trim();
        final String cell = txtCell.getText().toString().trim();
        final String email = txtEmail.getText().toString().trim();
        final String address = txtAddress.getText().toString().trim();
        final String trade_license = txtTradeLicense.getText().toString().trim();
        final String password = txtPassword.getText().toString().trim();


        //Checking  field/validation
        if (company_name.isEmpty()) {
            txtCompanyName.setError("Please enter company name !");
            requestFocus(txtCompanyName);
        } else if (address.isEmpty()) {
            txtAddress.setError("Please enter address !");
            requestFocus(txtAddress);
        } else if (trade_license.isEmpty()) {
            txtTradeLicense.setError("Please enter trade license !");
            requestFocus(txtTradeLicense);
        }

        else if (email.isEmpty() || email.contains(" ") || !email.contains("@") || !email.contains(".") ) {
            txtEmail.setError("Please enter correct email!");
            requestFocus(txtEmail);
        }


        //Checking username field/validation
        else if (cell.isEmpty() || cell.length()<11 || cell.contains(" ") || cell.charAt(0)!='0' ||cell.charAt(1)!='1' ) {
            txtCell.setError("Please enter correct cell !");
            requestFocus(txtCell);
        }


        //Checking password field/validation
        else if (password.length() < 4) {

            txtPassword.setError("Password at least 4 character long !");
            requestFocus(txtPassword);

        }

        //showing progress dialog
        else {
            loading = new ProgressDialog(this);
            loading.setIcon(R.drawable.wait_icon);
            loading.setTitle("Sign up");
            loading.setMessage("Please wait....");
            loading.show();

            //Creating a string request
            StringRequest stringRequest = new StringRequest(Request.Method.POST, COMPANY_SIGNUP_URL,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {


                            //for track response in logcat
                            Log.d("RESPONSE", response);


                            //If we are getting success from server
                            if (response.equalsIgnoreCase(SignUpConfig.SIGNUP_SUCCESS)) {


                                loading.dismiss();
                                //Starting profile activity
                                Intent intent = new Intent(CompanySignUp.this, SignInActivity.class);
                                Toast.makeText(CompanySignUp.this, "Sign up successful", Toast.LENGTH_SHORT).show();
                                startActivity(intent);

                                finish();

                            } else if (response.equalsIgnoreCase(SignUpConfig.USER_EXISTS)) {

                                Toast.makeText(CompanySignUp.this, "User already exists!", Toast.LENGTH_SHORT).show();
                                loading.dismiss();

                            }


                            else if (response.equalsIgnoreCase("failure") ) {

                                Toast.makeText(CompanySignUp.this, "Failure", Toast.LENGTH_SHORT).show();
                                loading.dismiss();

                            }

                        }
                    },

                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            //You can handle error here if you want

                            Toast.makeText(CompanySignUp.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                            loading.dismiss();
                        }
                    }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    //Adding parameters to request

                    params.put(SignUpConfig.KEY_COMPANY_NAME, company_name);
                    params.put(SignUpConfig.KEY_ADDRESS, address);
                    params.put(SignUpConfig.KEY_TRADE_LICENSE, trade_license);
                    params.put(SignUpConfig.KEY_EMAIL, email);
                    params.put(SignUpConfig.KEY_CELL, cell);
                    params.put(SignUpConfig.KEY_PASSWORD, password);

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
