package com.premier.p2p.signup;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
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

import static com.premier.p2p.R.id.cell;
import static com.premier.p2p.R.id.email;

public class SignUpActivity extends AppCompatActivity {


    private boolean loggedIn = false;
    private ProgressDialog loading;
    ImageView signUpBack;


    MyTextView txtSignup;
    MyEditText etxtFname,etxtLname, etxtGender, etxtEmail, etxtCell, etxtUsername, etxtPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up_actitvity);

        etxtFname = (MyEditText) findViewById(R.id.fname);
        etxtLname = (MyEditText) findViewById(R.id.lname);
        etxtGender = (MyEditText) findViewById(R.id.gender);
        etxtEmail = (MyEditText) findViewById(email);
        etxtCell = (MyEditText) findViewById(cell);
        etxtUsername = (MyEditText) findViewById(R.id.username);
        etxtPassword = (MyEditText) findViewById(R.id.password);


        signUpBack = (ImageView) findViewById(R.id.signupback);

        txtSignup = (MyTextView) findViewById(R.id.btnBankNext);


        signUpBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });


        //For choosing gender and open alert dialog
        etxtGender.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                final String[] cityList = {"Male", "Female"};

                AlertDialog.Builder builder = new AlertDialog.Builder(SignUpActivity.this, R.style.MyDialogTheme);
                builder.setTitle("Select your gender");
                builder.setIcon(R.drawable.gender);


                builder.setCancelable(false);
                builder.setItems(cityList, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int position) {
                        switch (position) {
                            case 0:


                                etxtGender.setText("Male");
                                break;

                            case 1:

                                etxtGender.setText("Female");
                                break;
                        }
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int position) {
                        dialog.dismiss();
                    }
                });


                AlertDialog genderTypeDialog = builder.create();

                genderTypeDialog.show();
            }

        });




        txtSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                signup();

            }
        });


    }


    private void signup() {
        //Getting values from edit texts
        final String fname = etxtFname.getText().toString().trim();
        final String lname = etxtLname.getText().toString().trim();
        final String gender = etxtGender.getText().toString().trim();
        final String email = etxtEmail.getText().toString().trim();
        final String cell = etxtCell.getText().toString().trim();
        final String username = etxtUsername.getText().toString().trim();
        final String password = etxtPassword.getText().toString().trim();


        //Checking  field/validation
        if (fname.isEmpty()) {
            etxtFname.setError("Please enter first name !");
            requestFocus(etxtFname);
        } else if (lname.isEmpty()) {
            etxtLname.setError("Please enter last name !");
            requestFocus(etxtLname);
        } else if (gender.isEmpty()) {
            etxtGender.setError("Please enter your gender !");
            requestFocus(etxtGender);
        }

        else if (email.isEmpty() || email.contains(" ") || !email.contains("@") || !email.contains(".") ) {
            etxtEmail.setError("Please enter correct email!");
            requestFocus(etxtEmail);
        }


        //Checking username field/validation
       else if (cell.isEmpty() || cell.length()<11 || cell.contains(" ") || cell.charAt(0)!='0' ||cell.charAt(1)!='1' ) {
            etxtCell.setError("Please enter correct cell !");
            requestFocus(etxtCell);
        }

        //Checking username field/validation
        else  if (username.isEmpty()) {
            etxtUsername.setError("Please enter username !");
            requestFocus(etxtUsername);
        }


        //Checking username field/validation
        else  if (username.contains(" ")) {
            etxtUsername.setError("Please remove space in username!");
            requestFocus(etxtUsername);
        }



        //Checking password field/validation
        else if (password.length() < 4) {

            etxtPassword.setError("Password at least 4 character long !");
            requestFocus(etxtPassword);

        }

        //showing progress dialog
        else {
            loading = new ProgressDialog(this);
            loading.setIcon(R.drawable.wait_icon);
            loading.setTitle("Sign up");
            loading.setMessage("Please wait....");
            loading.show();

            //Creating a string request
            StringRequest stringRequest = new StringRequest(Request.Method.POST, SignUpConfig.LOGIN_URL,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {


                            //for track response in logcat
                            Log.d("RESPONSE", response);


                            //If we are getting success from server
                            if (response.equalsIgnoreCase(SignUpConfig.SIGNUP_SUCCESS)) {


                                loading.dismiss();
                                //Starting profile activity
                                Intent intent = new Intent(SignUpActivity.this, SignInActivity.class);
                                Toast.makeText(SignUpActivity.this, "Sign up successful", Toast.LENGTH_SHORT).show();
                                startActivity(intent);

                                finish();

                            } else if (response.equalsIgnoreCase(SignUpConfig.USER_EXISTS)) {

                                Toast.makeText(SignUpActivity.this, "User already exists!", Toast.LENGTH_SHORT).show();
                                loading.dismiss();

                            }

                        }
                    },

                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            //You can handle error here if you want

                            Toast.makeText(SignUpActivity.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                            loading.dismiss();
                        }
                    }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    //Adding parameters to request

                    params.put(SignUpConfig.KEY_FNAME, fname);
                    params.put(SignUpConfig.KEY_LNAME, lname);
                    params.put(SignUpConfig.KEY_GENDER, gender);
                    params.put(SignUpConfig.KEY_EMAIL, email);
                    params.put(SignUpConfig.KEY_CELL, cell);
                    params.put(SignUpConfig.KEY_USERNAME, username);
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
