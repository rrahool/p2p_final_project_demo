package com.premier.p2p.nav_drawer.my_loan;


import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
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
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.db_config.MyLoanConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import es.dmoral.toasty.Toasty;

/**
 * A simple {@link Fragment} subclass.
 */
public class My_Loan extends Fragment {


    ListView CustomList;
    String userCell;
    private ProgressDialog loading;
    ImageView imgNoData;




    public My_Loan() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v= inflater.inflate(R.layout.fragment_my__loan, container, false);
        CustomList=(ListView)v.findViewById(R.id.myLoanList);
        imgNoData=(ImageView)v.findViewById(R.id.imgNoData);


        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getContext().getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;



        getData();

        return v;
    }


    private void getData() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(getActivity());
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();

        String url = MyLoanConfig.DATA_URL + userCell;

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
                        Toasty.error(getActivity(), "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(getActivity());
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {



        JSONObject jsonObject = null;
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(MyLoanConfig.JSON_ARRAY);

            if (result.length()==0)
            {
                Toasty.error(getActivity(), "No Data Available!", Toast.LENGTH_SHORT).show();
                imgNoData.setImageResource(R.drawable.nodata);
            }
            else
            {

            for (int i = 0; i < result.length(); i++) {
                JSONObject jo = result.getJSONObject(i);
                String amount = jo.getString(MyLoanConfig.KEY_AMOUNT);
                String percentage = jo.getString(MyLoanConfig.KEY_PERCENTAGE);
                String duration = jo.getString(MyLoanConfig.KEY_DURATION);
                String loanId = jo.getString(MyLoanConfig.KEY_LOAN_ID);


                HashMap<String, String> user_msg = new HashMap<>();
                user_msg.put(MyLoanConfig.KEY_AMOUNT, "Loan Amount Tk. " + amount);
                user_msg.put(MyLoanConfig.KEY_PERCENTAGE, "Percentage: " + percentage + "%");
                user_msg.put(MyLoanConfig.KEY_DURATION, "Duration: " + duration + " Months");
                user_msg.put(MyLoanConfig.KEY_LOAN_ID, "Loan ID: " + loanId);

                list.add(user_msg);
            }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                getActivity(), list, R.layout.list_item,
                new String[]{MyLoanConfig.KEY_AMOUNT, MyLoanConfig.KEY_DURATION,MyLoanConfig.KEY_PERCENTAGE,MyLoanConfig.KEY_LOAN_ID},
                new int[]{R.id.txtAmount, R.id.txtDuration,R.id.txtPercentage,R.id.txtLoanId});
        CustomList.setAdapter(adapter);


        CustomList.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long l) {



                return false;
            }
        });



    }





    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //you can set the title for your toolbar here for different fragments different titles
        getActivity().setTitle("My Loan");


    }


}
