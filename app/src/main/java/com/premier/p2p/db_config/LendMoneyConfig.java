package com.premier.p2p.db_config;

/**
 * Created by Noor Mohammed on 12-Aug-2017.
 */

public class LendMoneyConfig {


    //access db from device
    public static final String LEND_MONEY_URL = "http://android.cseiiuc.cf/p2p/lendmoney.php";

    //Keys for email and password as defined in our $_POST['key'] in login.php
    public static final String KEY_AMOUNT = "amount";
    public static final String KEY_PERCENTAGE = "percentage";
    public static final String KEY_DURATION = "duration";
    public static final String KEY_CELL = "cell";



    //If server response is equal to this that means reg1 is successful
    public static final String LEND_SUCCESS = "success";

    //If server response is equal to this that means reg1 is error
    public static final String LEND_ERROR = "failure";





}
