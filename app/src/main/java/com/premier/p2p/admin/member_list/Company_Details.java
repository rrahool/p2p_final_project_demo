package com.premier.p2p.admin.member_list;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.premier.p2p.R;
import com.premier.p2p.admin.AdminHomeActivity;
import com.premier.p2p.db_config.ProfileConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Company_Details extends AppCompatActivity {



    private ImageView imgBankDoc,imgBack;

    private MyEditText txtBankDocName;

    private String KEY_PHOTO = "photo";
    private String KEY_NAME = "name";
    private String KEY_CELL = "cell";
    private String KEY_MODE = "mode";

    MyTextView btnAccept,btnReject;
    String userCell;

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/bank_doc.php?cell=";


    public static final String MEMBER_ACCEPT_URL = "http://android.cseiiuc.cf/p2p/member_accept.php?cell=";


    private ProgressDialog loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member__bank__details);


        btnAccept=(MyTextView)findViewById(R.id.btnAccept);
        btnReject=(MyTextView)findViewById(R.id.btnReject);
      //  btnUpload=(MyTextView)findViewById(R.id.btnUpload);

        txtBankDocName=(MyEditText)findViewById(R.id.txtDocName);
        imgBankDoc=(ImageView)findViewById(R.id.imgBankDoc);


        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Bank Details");

        userCell = getIntent().getExtras().getString("cell");

        getData();

        btnAccept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                AlertDialog.Builder builder = new AlertDialog.Builder(Company_Details.this);

                new AlertDialog.Builder(Company_Details.this)
                        .setIcon(R.drawable.loading)
                        .setMessage("want to active this member?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which)
                            {


                                // Perform Your Task Here--When Yes Is Pressed.
                                sendDataToServer(1);  //1 for accept, 0 for deactive
                                dialog.cancel();
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which)
                            {
                                // Perform Your Task Here--When No is pressed
                                dialog.cancel();
                            }
                        }).show();



            }
        });



        btnReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                AlertDialog.Builder builder = new AlertDialog.Builder(Company_Details.this);

                new AlertDialog.Builder(Company_Details.this)
                        .setIcon(R.drawable.loading)
                        .setMessage("Want to reject this member?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which)
                            {


                                // Perform Your Task Here--When Yes Is Pressed.
                                sendDataToServer(2);  // 2 for reject
                                dialog.cancel();
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which)
                            {
                                // Perform Your Task Here--When No is pressed
                                dialog.cancel();
                            }
                        }).show();


            }
        });


    }




    public void sendDataToServer(int value)
    {
        loading = new ProgressDialog(this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Processing");
        loading.setMessage("Please wait....");
        loading.show();


        final int getValue=value;

        //Creating a string request
        StringRequest stringRequest = new StringRequest(Request.Method.POST, MEMBER_ACCEPT_URL,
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


                            Intent intent = new Intent(Company_Details.this, AdminHomeActivity.class);

                            startActivity(intent);
                            if(getValue==1)
                            {
                                Toasty.success(Company_Details.this, " Member Accepted Successfully!", Toast.LENGTH_SHORT).show();
                            }
                            if (getValue==2)
                            {
                                Toasty.error(Company_Details.this, " Member Rejected!", Toast.LENGTH_SHORT).show();
                            }




                        }

                        else if(response.equalsIgnoreCase("exists"))
                        {
                            loading.dismiss();
                            Toasty.warning(Company_Details.this, "Exits", Toast.LENGTH_SHORT).show();
                        }

                        else if (response.equalsIgnoreCase("failure"))
                        {

                            loading.dismiss();
                            Toasty.error(Company_Details.this, "Error!!", Toast.LENGTH_SHORT).show();


                        }

                        else
                        {

                            loading.dismiss();
                            Toasty.error(Company_Details.this, "Network Error", Toast.LENGTH_SHORT).show();

                        }

                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        //You can handle error here if you want

                        Toasty.error(Company_Details.this, "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                }) {

            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                //Adding parameters to request

                params.put(KEY_CELL, userCell);
                params.put(KEY_MODE,""+getValue);


                //returning parameter
                return params;
            }
        };

        //Adding the string request to the queue
        RequestQueue requestQueue = Volley.newRequestQueue(Company_Details.this);
        requestQueue.add(stringRequest);

    }



    private void getData() {

        //showing progress dialog
        loading = new ProgressDialog(Company_Details.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();


        String url = DATA_URL + userCell;  // url for connecting php file

        StringRequest stringRequest = new StringRequest(url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                loading.dismiss();
                showJSON(response);
            }
        },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Log.d("Volley Error","Error:"+error);
                        //  Toast.makeText(getActivity(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                        Toasty.error(Company_Details.this, "No Internet Connection!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Company_Details.this);
        requestQueue.add(stringRequest);
    }


    private void showJSON(String response) {


        String name = "";
        String photo = "";



        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(ProfileConfig.JSON_ARRAY);
            JSONObject ProfileData = result.getJSONObject(0);

            name = ProfileData.getString(KEY_NAME);
            photo = ProfileData.getString(KEY_PHOTO);


        } catch (JSONException e) {
            e.printStackTrace();
        }

        Log.d("response",name);

        Log.d("img url",photo);
        Glide.with(this)
                .load(photo)  // img url
                .placeholder(R.drawable.load_image)
                .error(R.drawable.not_found)
                .into(imgBankDoc);

        txtBankDocName.setText(name);
        txtBankDocName.setEnabled(false);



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
