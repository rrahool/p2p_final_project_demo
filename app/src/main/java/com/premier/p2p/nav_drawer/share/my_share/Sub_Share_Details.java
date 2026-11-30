package com.premier.p2p.nav_drawer.share.my_share;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.text.InputType;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.admin.AdminHomeActivity;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.nav_drawer.Main_Nav;
import com.premier.p2p.utility.Constants;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Sub_Share_Details extends AppCompatActivity {

    MyTextView btnApply,btnActive,txtShareId,txtSubShareId,txtShareNumber,txtShareAmount,txtStatus;
    String getShareId,getSubShareId,getShareAmount,getShareNumber,getStatus,getCell,userCell;

    String buy_share,getShareType,getAccountType;

    public static final String KEY_SHARE_ID = "share_id";
    public static final String KEY_SUB_SHARE_ID = "sub_share_id";
    public static final String KEY_CELL = "cell";
    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_SHARE_NUMBER= "share_no";
    public static final String KEY_SHARE_TYPE= "share_type";
    public static final String KEY_OWNER_NAME= "owner_name";
    public static final String KEY_BORROWER_NAME= "borrower_name";
    public static final String KEY_BORROWER_CELL = "borrower_cell";
    public static final String KEY_BUY_SHARE_NO = "buy_share_no";

    public static final String SHARE_ACCEPT_URL = "http://android.cseiiuc.cf/p2p/accept_share.php";

    private String KEY_STATUS = "status";


    public int  mode=0;
    private ProgressDialog loading;

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/apply_share.php";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sub__share__details);

        txtShareId=(MyTextView)findViewById(R.id.txtShareId);
        txtSubShareId=(MyTextView)findViewById(R.id.txtCurrentSubShareId);
        txtShareNumber=(MyTextView)findViewById(R.id.txtShareQuantity);
        txtShareAmount=(MyTextView)findViewById(R.id.txtShareAmount);
        txtStatus=(MyTextView)findViewById(R.id.txtStatus);

        btnApply=(MyTextView)findViewById(R.id.btnApply);
        btnActive=(MyTextView)findViewById(R.id.btnActive);


//        btnActive.setVisibility(View.INVISIBLE);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Details");





        getShareId=getIntent().getExtras().getString("share_id");
        getSubShareId=getIntent().getExtras().getString("sub_share_id");
        getShareAmount=getIntent().getExtras().getString("share_amount");
        getShareNumber=getIntent().getExtras().getString("share_number");
        getStatus=getIntent().getExtras().getString("status");
        getCell=getIntent().getExtras().getString("cell");





        getShareType= getIntent().getExtras().getString("share_type");
        getAccountType= getIntent().getExtras().getString("account_type");


        txtShareId.setText(getShareId);
        txtSubShareId.setText("Sub Share ID "+getSubShareId);
        txtShareNumber.setText(getShareNumber);
        txtShareAmount.setText(getShareAmount);


        Log.d("Account Type",getAccountType);

        if (getAccountType.equals("admin"))
        {
            if(getStatus.equals("1"))
            {
                btnActive.setVisibility(View.INVISIBLE);
                btnApply.setVisibility(View.INVISIBLE);
            }
            else {
                btnApply.setVisibility(View.INVISIBLE);
                btnActive.setVisibility(View.VISIBLE);
            }
        }

        else if (getShareType.equals("personal"))
        {
            btnApply.setVisibility(View.INVISIBLE);
            btnActive.setVisibility(View.INVISIBLE);
        }

        else if (getShareType.equals("individual") || getShareType.equals("company"))
        {
            btnActive.setVisibility(View.INVISIBLE);
        }

        if(getStatus.equals("0")) {
            txtStatus.setText("Not Active");

        }

        else if(getStatus.equals("1"))
        {
            txtStatus.setText("ACTIVE");
        }

        //Fetching cell from shared preferences
        SharedPreferences sharedPreferences,prefMode;
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;


        Log.d(" CELL",getCell+"  "+userCell);

        if (userCell.equals(getCell))
        {
          btnApply.setVisibility(View.INVISIBLE);
        }

        prefMode=getSharedPreferences(Constants.PREFS_MEMBER_ACTIVE, Context.MODE_PRIVATE);

        mode=prefMode.getInt(Constants.MODE,0);

        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mode == 0) {
                    Toasty.error(Sub_Share_Details.this, "Please Complete Full Registration!", Toast.LENGTH_SHORT).show();
                }

                else if (mode == 2) {
                    Toasty.error(Sub_Share_Details.this, "Your account is rejected!", Toast.LENGTH_SHORT).show();
                }


               else if(getStatus.equals("0")) {
                    Toasty.error(Sub_Share_Details.this, "Share not active yet!", Toast.LENGTH_SHORT).show();

                }



                else if(mode==1) {

//                    AlertDialog.Builder builder = new AlertDialog.Builder(Sub_Share_Details.this);
//
//                    new AlertDialog.Builder(Sub_Share_Details.this)
//                            .setIcon(R.drawable.loading)
//                            .setMessage("Want to apply?")
//                            .setCancelable(false)
//                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
//                                public void onClick(DialogInterface dialog, int which) {
//
//
//                                    // Perform Your Task Here--When Yes Is Pressed.
//                                    sendDataToServer();
//                                    dialog.cancel();
//                                }
//                            })
//                            .setNegativeButton("No", new DialogInterface.OnClickListener() {
//                                public void onClick(DialogInterface dialog, int which) {
//                                    // Perform Your Task Here--When No is pressed
//                                    dialog.cancel();
//                                }
//                            }).show();
//


                    AlertDialog.Builder builder = new AlertDialog.Builder(Sub_Share_Details.this);
                    builder.setTitle("Input share number to buy");

                    // Set up the input
                    final EditText input = new EditText(Sub_Share_Details.this);
                   // Specify the type of input expected; this, for example, sets the input as a password, and will mask the text
                    input.setInputType(InputType.TYPE_CLASS_NUMBER);
                    builder.setView(input);

                   // Set up the buttons
                    builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            buy_share = input.getText().toString().trim();

                            if(buy_share.isEmpty())
                            {
                                Toasty.error(Sub_Share_Details.this, "Share number not empty!", Toast.LENGTH_SHORT).show();

                            }

                            int total_share= Integer.valueOf(getShareNumber);
                            int share_no= Integer.valueOf(buy_share);

                            if(share_no>total_share || share_no<=0)
                            {
                                Toasty.error(Sub_Share_Details.this, "Wrong Input", Toast.LENGTH_SHORT).show();
                            }

                            else
                            {
                                sendDataToServer(buy_share);
                            }

                        }
                    });


                    builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.cancel();
                        }
                    });

                    builder.show();

                }

                else
                {
                    Toasty.error(Sub_Share_Details.this, "Something wrong", Toast.LENGTH_SHORT).show();
                }

            }




        });









        btnActive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                    AlertDialog.Builder builder = new AlertDialog.Builder(Sub_Share_Details.this);

                    new AlertDialog.Builder(Sub_Share_Details.this)
                            .setIcon(R.drawable.loading)
                            .setMessage("Want to active?")
                            .setCancelable(false)
                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {


                                    //call function
                                    // Perform Your Task Here--When Yes Is Pressed.
                                   // sendDataToServer();
                                    Active_Share(1);
                                    dialog.cancel();
                                }
                            })
                            .setNegativeButton("No", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                    // Perform Your Task Here--When No is pressed
                                    dialog.cancel();
                                }
                            }).show();



            }
        });
    }



    public void Active_Share(int value)
    {
        loading = new ProgressDialog(this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Processing");
        loading.setMessage("Please wait....");
        loading.show();


        final int getValue=value;

        //Creating a string request
        StringRequest stringRequest = new StringRequest(Request.Method.POST, SHARE_ACCEPT_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {


                        //for track response in logcat
                        Log.d("RESPONSE", response);
                        // Log.d("RESPONSE", userCell);


                        //If we are getting success from server
                        if (response.equalsIgnoreCase("success")) {


                            loading.dismiss();
                            //Starting profile activity


                            Intent intent = new Intent(Sub_Share_Details.this, AdminHomeActivity.class);

                            startActivity(intent);


                                Toasty.success(Sub_Share_Details.this, " Active Successfully!", Toast.LENGTH_SHORT).show();


                        }


                        else if (response.equalsIgnoreCase("failure"))
                        {

                            loading.dismiss();
                            Toasty.error(Sub_Share_Details.this, "Error!!", Toast.LENGTH_SHORT).show();


                        }

                        else
                        {

                            loading.dismiss();
                            Toasty.error(Sub_Share_Details.this, "Network Error", Toast.LENGTH_SHORT).show();

                        }

                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //You can handle error here if you want

                        Toasty.error(Sub_Share_Details.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                }) {

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                //Adding parameters to request

                params.put(KEY_SHARE_ID, getShareId);
                params.put(KEY_SUB_SHARE_ID, getSubShareId);
                params.put(KEY_STATUS,""+getValue);


                //returning parameter
                return params;
            }
        };

        //Adding the string request to the queue
        RequestQueue requestQueue = Volley.newRequestQueue(Sub_Share_Details.this);
        requestQueue.add(stringRequest);

    }




    public void sendDataToServer(final String buy_share_no)
    {
        loading = new ProgressDialog(this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Apply Share");
        loading.setMessage("Please wait....");
        loading.show();


        //Creating a string request
        StringRequest stringRequest = new StringRequest(Request.Method.POST, DATA_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {


                        //for track response in logcat
                        Log.d("RESPONSE", response);
                        // Log.d("RESPONSE", userCell);


                        //If we are getting success from server
                        if (response.equalsIgnoreCase("success")) {


                            loading.dismiss();
                            //Starting profile activity


                            Intent intent = new Intent(Sub_Share_Details.this, Main_Nav.class);
                            Toasty.success(Sub_Share_Details.this, " Successful", Toast.LENGTH_SHORT).show();
                            startActivity(intent);




                        }


                        else if(response.equalsIgnoreCase("limit_over"))
                        {
                            loading.dismiss();
                            Toasty.error(Sub_Share_Details.this, "You can't apply for loan! Maximum 3 loans are allowed", Toast.LENGTH_SHORT).show();
                        }
                        else if(response.equalsIgnoreCase("exists"))
                        {
                            loading.dismiss();
                            Toasty.warning(Sub_Share_Details.this, "You can't apply for loan!", Toast.LENGTH_SHORT).show();
                        }

                        else if (response.equalsIgnoreCase("failure"))
                        {

                            loading.dismiss();
                            Toasty.error(Sub_Share_Details.this, "Error!!", Toast.LENGTH_SHORT).show();


                        }

                        else
                        {

                            loading.dismiss();
                            Toasty.error(Sub_Share_Details.this, "Network Error", Toast.LENGTH_SHORT).show();

                        }

                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //You can handle error here if you want

                        Toasty.error(Sub_Share_Details.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                }) {

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                //Adding parameters to request

                params.put(KEY_SHARE_ID, getShareId);
                params.put(KEY_SUB_SHARE_ID, getSubShareId);
                params.put(KEY_AMOUNT, getShareAmount);
                params.put(KEY_CELL, getCell);
                params.put(KEY_SHARE_NUMBER, getShareNumber);
                params.put(KEY_BORROWER_CELL, userCell);
                params.put(KEY_BUY_SHARE_NO, buy_share_no);


                //returning parameter
                return params;
            }
        };

        //Adding the string request to the queue
        RequestQueue requestQueue = Volley.newRequestQueue(Sub_Share_Details.this);
        requestQueue.add(stringRequest);

    }


    //for back button
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // app icon in action bar clicked; goto parent activity.
                this.finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
}
