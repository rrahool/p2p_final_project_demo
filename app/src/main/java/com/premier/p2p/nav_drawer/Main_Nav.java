package com.premier.p2p.nav_drawer;

import android.content.Intent;
import android.os.Bundle;
import android.support.design.widget.NavigationView;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.widget.Toast;

import com.premier.p2p.R;
import com.premier.p2p.nav_drawer.current_loan.Current_Loan;
import com.premier.p2p.nav_drawer.current_share.Current_Share;
import com.premier.p2p.nav_drawer.full_registration.Registration_Step1;
import com.premier.p2p.nav_drawer.lend_money.LendMoney;
import com.premier.p2p.nav_drawer.loan_offers.LoanOffers;
import com.premier.p2p.nav_drawer.my_loan.My_Loan;
import com.premier.p2p.nav_drawer.notification.Notification;
import com.premier.p2p.nav_drawer.profile.ProfileFragment;
import com.premier.p2p.nav_drawer.share.Share;
import com.premier.p2p.nav_drawer.sold_share.Sold_Share;
import com.premier.p2p.signin.SignInActivity;

public class Main_Nav extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    //for double back press to exit
    private static final int TIME_DELAY = 2000;
    private static long back_pressed;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);




           setContentView(R.layout.activity_main__nav);

            Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);


            DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
            drawer.setDrawerListener(toggle);
            toggle.syncState();

            NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
            navigationView.setNavigationItemSelectedListener(this);

            //for default selected fragment
            displaySelectedScreen(R.id.nav_profile);

    }


    //double backpress to exit
    @Override
    public void onBackPressed() {
        if (back_pressed + TIME_DELAY > System.currentTimeMillis()) {
            super.onBackPressed();
        } else {
            Toast.makeText(this, "Press once again to exit!",
                    Toast.LENGTH_SHORT).show();
        }
        back_pressed = System.currentTimeMillis();
    }


//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        // Inflate the menu; this adds items to the action bar if it is present.
//        getMenuInflater().inflate(R.menu.main__nav, menu);
//        return true;
//    }

//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        // Handle action bar item clicks here. The action bar will
//        // automatically handle clicks on the Home/Up button, so long
//        // as you specify a parent activity in AndroidManifest.xml.
//        int id = item.getItemId();
//
//        //noinspection SimplifiableIfStatement
//        if (id == R.id.action_settings) {
//            return true;
//        }
//
//        return super.onOptionsItemSelected(item);
//    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {

        displaySelectedScreen(item.getItemId());

        return true;
    }


    private void displaySelectedScreen(int itemId) {

        //creating fragment object
        Fragment fragment = null;

        //initializing the fragment object which is selected
        switch (itemId) {
            case R.id.nav_profile:
                fragment = new ProfileFragment();
                break;
            case R.id.nav_full_registration:
                fragment = new Registration_Step1();
                break;

            case R.id.nav_current_loan:
                fragment = new Current_Loan();
                break;
            case R.id.nav_notification:
                fragment = new Notification();
                break;

            case R.id.nav_my_loan:
                fragment = new My_Loan();
                break;

            case R.id.nav_lend_money:
                fragment = new LendMoney();
                break;

            case R.id.nav_loan_offers:
                fragment = new LoanOffers();
                break;


            case R.id.nav_my_share:
                fragment = new Share();
                break;

            case R.id.nav_current_share:
                fragment = new Current_Share();
                break;


            case R.id.nav_sold_share:
                fragment = new Sold_Share();
                break;

//            case R.id.nav_help:
//                fragment = new Help();
//                break;
//
//            case R.id.nav_about:
//                fragment = new About();
//                break;

            case R.id.nav_logout:

                Intent intent=new Intent(this,SignInActivity.class);
                //startActivity(new Intent(this, SignInActivity.class));
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                break;

        }

        //replacing the fragment
        if (fragment != null) {
            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            ft.replace(R.id.content_frame, fragment);
            ft.commit();
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);

    }
}


