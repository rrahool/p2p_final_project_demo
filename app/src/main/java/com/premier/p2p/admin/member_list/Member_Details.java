package com.premier.p2p.admin.member_list;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.ProfileConfig;
import com.premier.p2p.utility.Constants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Member_Details extends AppCompatActivity {



    MyTextView txtName,txtName2,txtWarning,txtGender,txtCell,txtEmail,btnMoreDetails;

    String UserCell;

    private ProgressDialog loading;

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/member_details.php?cell=";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member__details);


        txtName=(MyTextView)findViewById(R.id.txtLoanId);
        txtName2=(MyTextView)findViewById(R.id.txtName2);
        txtCell=(MyTextView)findViewById(R.id.txtCell);
        txtEmail=(MyTextView)findViewById(R.id.txtEmail);
        txtGender=(MyTextView)findViewById(R.id.txtGender);
        txtWarning=(MyTextView)findViewById(R.id.txtWarning);

        btnMoreDetails=(MyTextView)findViewById(R.id.btnMoreDetails);


        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Member Profile");


        UserCell=getIntent().getExtras().getString("cell").trim();
        getData();

        btnMoreDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(Member_Details.this,MemberFullDetails.class);
                intent.putExtra("cell",UserCell);
                startActivity(intent);

            }
        });

    }


    private void getData() {

        //showing progress dialog
        loading = new ProgressDialog(Member_Details.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();


        String url = DATA_URL + UserCell;  // url for connecting php file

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
                        Toasty.error(Member_Details.this, "No Internet Connection!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Member_Details.this);
        requestQueue.add(stringRequest);
    }


    private void showJSON(String response) {


        String fname = "";
        String lname = "";
        String email = "";
        String cell = "";
        String gender = "";
        //String fullName="";
        int mode=0;


        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(ProfileConfig.JSON_ARRAY);
            JSONObject ProfileData = result.getJSONObject(0);

            fname = ProfileData.getString(ProfileConfig.KEY_FNAME);
            lname = ProfileData.getString(ProfileConfig.KEY_LNAME);
            cell = ProfileData.getString(ProfileConfig.KEY_CELL);
            email = ProfileData.getString(ProfileConfig.KEY_EMAIL);
            gender = ProfileData.getString(ProfileConfig.KEY_GENDER);
            mode = ProfileData.getInt(ProfileConfig.KEY_MODE);

            //Concatenate first name & last name string
            // fullName=fname + " "+lname;


        } catch (JSONException e) {
            e.printStackTrace();
        }

        //textViewResult.setText("Name:\t"+name+"\nAddress:\t" +address+ "\nVice Chancellor:\t"+ vc);

        txtName.setText(fname+" "+lname);
        txtName2.setText(fname+" "+lname);
        txtGender.setText(gender);
        txtCell.setText(cell);
        txtEmail.setText(email);

        Log.d("names",fname);
        //Log.d("names2",fullName);

        if(mode== Constants.AccountActive)
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("Account Status: ACTIVE");
            txtWarning.setTextColor(Color.GREEN);

        }
        else
        {
            txtWarning.setVisibility(View.VISIBLE);
            txtWarning.setText("Account Status: Not Activated");

        }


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
