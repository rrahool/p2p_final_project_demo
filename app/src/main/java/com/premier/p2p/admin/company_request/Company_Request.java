package com.premier.p2p.admin.company_request;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.MyLoanConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import es.dmoral.toasty.Toasty;

public class Company_Request extends AppCompatActivity {


    ListView CustomList;
    String getValue;
    private ProgressDialog loading;

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/company_list.php";

    public static final String KEY_NAME="first_name";
    public static final String KEY_EMAIL="email";
    public static final String KEY_CELL="cell";
    public static final String KEY_ADDRESS="address";
    public static final String KEY_TRADE_LICENCE="trade_licence";
    public static final String KEY_STATUS="status";

    int MAX_SIZE=999;
    public String myCell[]=new String[MAX_SIZE];
    public String myName[]=new String[MAX_SIZE];
    public String myEmail[]=new String[MAX_SIZE];
    public String myAddress[]=new String[MAX_SIZE];
    public String myTradeLicence[]=new String[MAX_SIZE];
    public String myStatus[]=new String[MAX_SIZE];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comapny__request);

        getValue=getIntent().getExtras().getString("company");

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Company List");

        CustomList=(ListView)findViewById(R.id.CompanyListView);
        getData();

    }
    private void getData() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(Company_Request.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();

        String url = DATA_URL+"?value="+getValue ;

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

                        loading.dismiss();
                        Toasty.error(Company_Request.this, "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Company_Request.this);
        requestQueue.add(stringRequest);
    }


    private void showJSON(String response) {



        JSONObject jsonObject = null;
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(MyLoanConfig.JSON_ARRAY);
            for (int i = 0; i < result.length(); i++) {
                JSONObject jo = result.getJSONObject(i);
                String name = jo.getString(KEY_NAME);
                String email = jo.getString(KEY_EMAIL);
                String cell = jo.getString(KEY_CELL);
                String address = jo.getString(KEY_ADDRESS);
                String trade_licence = jo.getString(KEY_TRADE_LICENCE);
                String status = jo.getString(KEY_STATUS);

                //String myCell[]=new String[result.length()];
                //String myCell[]=new String[result.length()];
                myName[i]=jo.getString(KEY_NAME);
                myEmail[i]=jo.getString(KEY_EMAIL);
                myCell[i]=jo.getString(KEY_CELL);
                myAddress[i]=jo.getString(KEY_ADDRESS);
                myTradeLicence[i]=jo.getString(KEY_TRADE_LICENCE);
                myStatus[i]=jo.getString(KEY_STATUS);







                HashMap<String, String> user_msg = new HashMap<>();
                user_msg.put(KEY_NAME, name);
                user_msg.put(KEY_EMAIL,email);
                user_msg.put(KEY_CELL,cell);

                list.add(user_msg);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                Company_Request.this, list, R.layout.member_list_items,
                new String[]{KEY_NAME, KEY_EMAIL,KEY_CELL},
                new int[]{R.id.txtLoanId, R.id.txtEmail,R.id.txtCell});
        CustomList.setAdapter(adapter);




        CustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {



                Intent intent=new Intent(Company_Request.this,Company_Details.class);
                intent.putExtra("name",myName[position]);
                intent.putExtra("cell",myCell[position]);
                intent.putExtra("address",myAddress[position]);
                intent.putExtra("trade_licence",myTradeLicence[position]);
                intent.putExtra("email",myEmail[position]);
                intent.putExtra("status",myStatus[position]);

                intent.putExtra("value",getValue);

                Log.d("CELL",myCell[position]);
                startActivity(intent);



            }
        });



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
