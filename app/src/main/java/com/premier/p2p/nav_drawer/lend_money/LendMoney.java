package com.premier.p2p.nav_drawer.lend_money;


import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.LendMoneyConfig;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.db_config.Reg1Config;
import com.premier.p2p.nav_drawer.my_loan.My_Loan;
import com.premier.p2p.utility.Constants;

import java.util.HashMap;
import java.util.Map;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;


/**
 * A simple {@link Fragment} subclass.
 */
public class LendMoney extends Fragment {

    MyEditText txtAmout,txtPercentage,txtDuration;
    MyTextView btnSubmit;

    String userCell;
    private ProgressDialog loading;

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/check_borrower.php?cell=";


    public int  mode=0;

    public LendMoney() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        // Inflate the layout for this fragment
        View v= inflater.inflate(R.layout.fragment_lend_money, container, false);
        txtAmout=(MyEditText)v.findViewById(R.id.amount);
        txtPercentage=(MyEditText)v.findViewById(R.id.txtAmount);
        txtDuration=(MyEditText)v.findViewById(R.id.txtPercentage);
        btnSubmit=(MyTextView) v.findViewById(R.id.btnSubmit);



        SharedPreferences sharedPreferences,prefMode;

        //Fetching cell from shared preferences
        sharedPreferences =getContext().getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;



        prefMode=getActivity().getSharedPreferences(Constants.PREFS_MEMBER_ACTIVE,Context.MODE_PRIVATE);
        mode=prefMode.getInt(Constants.MODE,0);


        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (mode == 0) {
                    Toasty.error(getActivity(), "Please Complete Full Registration!", Toast.LENGTH_SHORT).show();
                }


                if (mode == 3) {
                    Toasty.error(getActivity(), "Account Pending. Wait for admin approval!", Toast.LENGTH_SHORT).show();
                }

                else if (mode == 2) {
                    Toasty.error(getActivity(), "Your account is rejected!", Toast.LENGTH_SHORT).show();
                }


                 else if(mode==1){

                    AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

                    new AlertDialog.Builder(getActivity())
                            .setIcon(R.drawable.loading)
                            .setMessage("Are you want to create a loan offer ?")
                            .setCancelable(false)
                            .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {


                                    // Perform Your Task Here--When Yes Is Pressed.
                                   // sendDataToServer();
                                    getData();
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


                else
                {
                    Toasty.error(getActivity(), "Something Wrong !", Toast.LENGTH_SHORT).show();
                }
            }
        });


        return v;
    }


//Method for send data to remote server
    public void sendDataToServer()
    {
        final String amount=txtAmout.getText().toString().trim();
        final String percentage=txtPercentage.getText().toString().trim();
        final String duration=txtDuration.getText().toString().trim();

        if (amount.isEmpty())
        {
            txtAmout.setError("Input Amount!");
            requestFocus(txtAmout);

        }


        else if (percentage.isEmpty())
        {
            txtPercentage.setError("Input Percentage!");
            requestFocus(txtPercentage);

        }

        else if (duration.isEmpty())
        {
            txtDuration.setError("Input Duration!");
            requestFocus(txtDuration);

        }


        else
        {
            loading = new ProgressDialog(getActivity());
            loading.setIcon(R.drawable.wait_icon);
            loading.setTitle("Lend Money");
            loading.setMessage("Please wait....");
            loading.show();



            //Creating a string request
            StringRequest stringRequest = new StringRequest(Request.Method.POST, LendMoneyConfig.LEND_MONEY_URL,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {


                            //for track response in logcat
                            Log.d("RESPONSE", response);
                            Log.d("RESPONSE", userCell);


                            //If we are getting success from server
                            if (response.equalsIgnoreCase(LendMoneyConfig.LEND_SUCCESS)) {


                                loading.dismiss();
                                //Starting profile activity


                               // Intent intent = new Intent(getActivity(), Registration_Step2.class);
                                Toasty.success(getActivity(), " Successful", Toast.LENGTH_SHORT).show();
                                //startActivity(intent);


                                //Going from one fragment to another fragment
                                FragmentTransaction t = getFragmentManager().beginTransaction();
                                Fragment mFrag = new My_Loan();       //Fagment class name
                                t.replace(R.id.content_frame, mFrag); //main content layout
                                t.commit();
                                //Going from one fragment to another fragment


                            }

                            else if (response.equalsIgnoreCase(LendMoneyConfig.LEND_ERROR))
                            {

                                loading.dismiss();
                                Toasty.error(getActivity(), "Error!!", Toast.LENGTH_SHORT).show();


                            }

                            else
                            {

                                loading.dismiss();
                                Toasty.error(getActivity(), "Network Error", Toast.LENGTH_SHORT).show();

                            }

                        }
                    },

                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            //You can handle error here if you want

                            Toasty.error(getActivity(), "No Internet Connection or \nThere is an error !!!", Toast.LENGTH_LONG).show();
                            loading.dismiss();
                        }
                    }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<>();
                    //Adding parameters to request

                    params.put(LendMoneyConfig.KEY_AMOUNT, amount);
                    params.put(LendMoneyConfig.KEY_PERCENTAGE, percentage);
                    params.put(LendMoneyConfig.KEY_DURATION, duration);
                    params.put(Reg1Config.KEY_CELL, userCell);

                    //returning parameter
                    return params;
                }
            };

            //Adding the string request to the queue
            RequestQueue requestQueue = Volley.newRequestQueue(getActivity());
            requestQueue.add(stringRequest);




        }

    }




    private void getData() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(getActivity());
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Checking");
        loading.setMessage("Please wait....");
        loading.show();


        String url = DATA_URL + userCell;  // url for connecting php file

        StringRequest stringRequest = new StringRequest(url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                loading.dismiss();

                if(response.equalsIgnoreCase("exits"))
                {

                    Toasty.error(getActivity(), "You can't lend money!!", Toast.LENGTH_SHORT).show();
                }

                else if(response.equalsIgnoreCase("no_exits"))
                {

                   sendDataToServer();
                }

                else
                {
                    Toasty.error(getActivity(), "Error!", Toast.LENGTH_SHORT).show();
                }


            }
        },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Log.d("Volley Error","Error:"+error);
                        //  Toast.makeText(getActivity(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                        Toasty.error(getActivity(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(getActivity());
        requestQueue.add(stringRequest);
    }







    //for request focus
    private void requestFocus(View view) {
        if (view.requestFocus()) {
         getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //you can set the title for your toolbar here for different fragments different titles
        getActivity().setTitle("Lend Money");


    }

}
