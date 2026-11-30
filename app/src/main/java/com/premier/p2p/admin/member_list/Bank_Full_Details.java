package com.premier.p2p.admin.member_list;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.ProfileConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Bank_Full_Details extends AppCompatActivity {

    MyTextView btnNext3,btnBack;
    MyEditText txtBankName,txtBankAcNo,txtCardNo,txtBranchName,txtBankAddress;

    private ProgressDialog loading;
    ImageView imgBack;
    String userCell;



    public static final String KEY_NAME="name";
    public static final String KEY_AC_NO="ac_no";
    public static final String KEY_CARD_NO="card_no";
    public static final String KEY_BRANCH="branch";
    public static final String KEY_ADDRESS="address";

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/show_bank_info.php?cell=";



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bank__full__details);

        btnNext3=(MyTextView)findViewById(R.id.btnBankNext);

        txtBankName=(MyEditText)findViewById(R.id.txtBankName);
        txtBankAcNo=(MyEditText)findViewById(R.id.txtBankAcNo);
        txtCardNo=(MyEditText)findViewById(R.id.txtCardNo);
        txtBranchName=(MyEditText)findViewById(R.id.txtBranchName);
        txtBankAddress=(MyEditText)findViewById(R.id.txtBankAddress);



        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Bank Details");

        userCell = getIntent().getExtras().getString("cell");

        btnNext3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(Bank_Full_Details.this,Company_Details.class);
                intent.putExtra("cell",userCell);
                startActivity(intent);

            }
        });

        getData();
    }



    private void getData() {

        //showing progress dialog
        loading = new ProgressDialog(Bank_Full_Details.this);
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
                        Toasty.error(Bank_Full_Details.this, "No Internet Connection!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Bank_Full_Details.this);
        requestQueue.add(stringRequest);
    }


    private void showJSON(String response) {


        String name = "";
        String ac_no = "";
        String card_no = "";
        String branch = "";
        String address= "";



        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(ProfileConfig.JSON_ARRAY);
            JSONObject ProfileData = result.getJSONObject(0);


            name = ProfileData.getString(KEY_NAME);
            ac_no = ProfileData.getString(KEY_AC_NO);
            card_no = ProfileData.getString(KEY_CARD_NO);
            branch = ProfileData.getString(KEY_BRANCH);
            address= ProfileData.getString(KEY_ADDRESS);

            //Concatenate first name & last name string
            // fullName=fname + " "+lname;


        } catch (JSONException e) {
            e.printStackTrace();
        }

        //textViewResult.setText("Name:\t"+name+"\nAddress:\t" +address+ "\nVice Chancellor:\t"+ vc);

        txtBankName.setText("Bank Name: "+name);
        txtBankAcNo.setText("Account No: "+ac_no);
        txtCardNo.setText("Card No: "+card_no);
        txtBranchName.setText("Branch Name: "+branch);
        txtBankAddress.setText("Bank Address: "+address);

        txtBankName.setEnabled(false);
        txtBankAcNo.setEnabled(false);
        txtCardNo.setEnabled(false);
        txtBranchName.setEnabled(false);
        txtBankAddress.setEnabled(false);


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
