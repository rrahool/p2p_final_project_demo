package com.premier.p2p.admin.member_list;

import android.app.ProgressDialog;
import android.content.Intent;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class MemberFullDetails extends AppCompatActivity {

    MyTextView btnNext1;
    MyEditText txtName,txtFname,txtMname,txtAddress,txtPaddress;
    private ProgressDialog loading;

    public static final String KEY_NAME="name";
    public static final String KEY_FNAME="fname";
    public static final String KEY_MNAME="mname";
    public static final String KEY_ADDRESS="address";
    public static final String KEY_PADDRESS="paddress";
    //public static final String KEY_CELL="cell";


    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/member_full_details.php?cell=";


    String userCell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_full_details);


        btnNext1=(MyTextView)findViewById(R.id.btnBankNext);
        txtName=(MyEditText) findViewById(R.id.txtLoanId);
        txtFname=(MyEditText)findViewById(R.id.txtFname) ;
        txtMname=(MyEditText)findViewById(R.id.txtMname) ;
        txtAddress=(MyEditText)findViewById(R.id.txtAddress) ;
        txtPaddress=(MyEditText)findViewById(R.id.txtPaddsress) ;



        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Member Full Details");
        userCell = getIntent().getExtras().getString("cell");

        getData();

        btnNext1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(MemberFullDetails.this,Passport_Info.class);
                intent.putExtra("cell",userCell);
                startActivity(intent);

            }
        });
    }



    private void getData() {

        //showing progress dialog
        loading = new ProgressDialog(MemberFullDetails.this);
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
                        Toasty.error(MemberFullDetails.this, "No Internet Connection!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(MemberFullDetails.this);
        requestQueue.add(stringRequest);
    }


    private void showJSON(String response) {


        String name = "";
        String fname = "";
        String mname = "";
        String address = "";
        String paddress= "";
        int mode=0;


        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(ProfileConfig.JSON_ARRAY);
            JSONObject ProfileData = result.getJSONObject(0);


            name = ProfileData.getString(KEY_NAME);
            fname = ProfileData.getString(KEY_FNAME);
            mname = ProfileData.getString(KEY_MNAME);
            address = ProfileData.getString(KEY_ADDRESS);
            paddress= ProfileData.getString(KEY_PADDRESS);

            //Concatenate first name & last name string
            // fullName=fname + " "+lname;


        } catch (JSONException e) {
            e.printStackTrace();
        }

        //textViewResult.setText("Name:\t"+name+"\nAddress:\t" +address+ "\nVice Chancellor:\t"+ vc);

        txtName.setText("Name: "+name);
        txtFname.setText("Father's Name: "+fname);
        txtMname.setText("Mother's Name: "+mname);
        txtAddress.setText("Present Address: "+address);
        txtPaddress.setText("Permanent Address: "+paddress);

        txtName.setEnabled(false);
        txtFname.setEnabled(false);
        txtMname.setEnabled(false);
        txtAddress.setEnabled(false);
        txtPaddress.setEnabled(false);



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
