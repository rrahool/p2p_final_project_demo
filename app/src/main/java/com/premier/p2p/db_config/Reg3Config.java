package com.premier.p2p.db_config;

/**
 * Created by Noor Mohammed on 28-Jul-2017.
 */

public class Reg3Config {
    //access db from device
    public static final String STEP3_URL = "http://android.cseiiuc.cf/p2p/regstep3.php";

    //Keys for email and password as defined in our $_POST['key'] in login.php
    public static final String KEY_BANK_NAME = "bank_name";
    public static final String KEY_AC_NO = "ac_no";
    public static final String KEY_CARD_NO = "card_no";
    public static final String KEY_BRANCH_NAME = "branch";
    public static final String KEY_BANK_ADDRESS = "bank_address";
    public static final String KEY_CELL = "cell";



    //If server response is equal to this that means reg1 is successful
    public static final String STEP3_SUCCESS = "success";

    //If server response is equal to this that means reg1 is error
    public static final String STEP3_ERROR = "failure";




}


