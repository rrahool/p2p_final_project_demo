package com.premier.p2p.admin.current_share;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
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

public class Admin_Current_Share extends AppCompatActivity {

    private ProgressDialog loading;
    ImageView imgNoData;
    ListView CustomList;
    TextView txtShareId,txtSubShareId,txtShareType,txtOwnerName,txtBorrowerName,txtOwnerCell,txtBorrowerCell,txtAmount,txtShareNumber;




    public static final String KEY_SHARE_ID = "share_id";
    public static final String KEY_SUB_SHARE_ID = "sub_share_id";

    public static final String KEY_OWNER_NAME = "owner_name";
    public static final String KEY_BORROWER_NAME = "borrower_name";

    public static final String KEY_OWNER_CELL = "owner_cell";
    public static final String KEY_BORROWER_CELL = "borrower_cell";

    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_SHARE_NUMBER = "share_number";
    public static final String KEY_SHARE_TYPE = "share_type";
    //public static final String KEY_CELL = "cell";

    public static final String DATA_URL= "http://android.cseiiuc.cf/p2p/active_share.php";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current__share);


        txtShareId=(TextView)findViewById(R.id.txtCurrentShareId);
        txtSubShareId=(TextView)findViewById(R.id.txtCurrentSubShareId);
        txtOwnerName=(TextView)findViewById(R.id.txtShareOwnerName);
        txtBorrowerName=(TextView)findViewById(R.id.txtShareBorrowerName);
        txtOwnerCell=(TextView)findViewById(R.id.txtShareOwnerCell);
        txtBorrowerCell=(TextView)findViewById(R.id.txtShareBorrowerCell);
        txtAmount=(TextView)findViewById(R.id.txtPrice);
        txtShareNumber=(TextView)findViewById(R.id.txtShareQuantity);
        txtShareType=(TextView)findViewById(R.id.txtCurrentShareType);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Current Active Share");


        CustomList=(ListView)findViewById(R.id.current_share_list);
        //call to function
        getData();



    }


    private void getData() {

        //showing progress dialog
        loading = new ProgressDialog(Admin_Current_Share.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();

        String url = DATA_URL;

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
                        Toasty.error(Admin_Current_Share.this, "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Admin_Current_Share.this);
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {


        Log.d("share json",response);


        JSONObject jsonObject = null;
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(MyLoanConfig.JSON_ARRAY);

            if (result.length()==0)
            {
                Toasty.error(Admin_Current_Share.this, "No Data Available!", Toast.LENGTH_SHORT).show();
                // imgNoData.setImageResource(R.drawable.nodata);
            }
            else
            {

                for (int i = 0; i < result.length(); i++) {
                    JSONObject jo = result.getJSONObject(i);

                    String share_id = jo.getString(KEY_SHARE_ID);
                    String sub_share_id = jo.getString(KEY_SUB_SHARE_ID);
                    String owner_name = jo.getString(KEY_OWNER_NAME);
                    String borrower_name = jo.getString(KEY_BORROWER_NAME);
                    String owner_cell = jo.getString(KEY_OWNER_CELL);
                    String borrower_cell = jo.getString(KEY_BORROWER_CELL);
                    String amount = jo.getString(KEY_AMOUNT);
                    String share_number = jo.getString(KEY_SHARE_NUMBER);
                    String share_type = jo.getString(KEY_SHARE_TYPE);



                    HashMap<String, String> user_msg = new HashMap<>();
                    user_msg.put(KEY_SHARE_ID, "Share ID: "+share_id);
                    user_msg.put(KEY_OWNER_NAME, owner_name);
                    user_msg.put(KEY_BORROWER_NAME, borrower_name);
                    user_msg.put(KEY_OWNER_CELL, owner_cell);
                    user_msg.put(KEY_BORROWER_CELL, borrower_cell);
                    user_msg.put(KEY_AMOUNT, amount);
                    user_msg.put(KEY_SUB_SHARE_ID, sub_share_id);
                    user_msg.put(KEY_SHARE_TYPE, share_type);
                    user_msg.put(KEY_SHARE_NUMBER, share_number);

                    list.add(user_msg);
                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                Admin_Current_Share.this, list, R.layout.current_share_list,
                new String[]{KEY_SHARE_ID,KEY_OWNER_NAME,KEY_BORROWER_NAME,KEY_OWNER_CELL,KEY_BORROWER_CELL,KEY_AMOUNT,KEY_SHARE_NUMBER,KEY_SUB_SHARE_ID,KEY_SHARE_TYPE},
                new int[]{R.id.txtCurrentShareId,R.id.txtShareOwnerName,R.id.txtShareBorrowerName,R.id.txtShareOwnerCell,R.id.txtShareBorrowerCell,R.id.txtPrice,R.id.txtShareQuantity,R.id.txtCurrentSubShareId,R.id.txtCurrentShareType});
        CustomList.setAdapter(adapter);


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
