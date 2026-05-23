package com.foodis.recipies.utils;

public final class Constants {   // holds all the constant string values that we use in the app so we dont have magic strings everywhere the bundle keys are imporant cuz if u typo them in one place the screen just silently breaks when u try to open it with constants u get a compile error instead

    private Constants() {
    }// no instances of this class needed just static stuff

    public static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";// the base url for themealdb api the trailing slash is needed by retrofit otherwise the url joining gets wierd

    public static final String MEAL_PAGE_URL = "https://www.themealdb.com/meal/";// fallback url for the share button when a recipe has no strSource u append the meal id to the end of this and it points to a page

    // bundle keys for fragment arguements

    public static final String ARG_MEAL_ID = "arg_meal_id";// meal id pased from a list screen into DetailFragment

    public static final String ARG_CATEGORY = "arg_category";// category name or search query pased into MealsFragment

    public static final String ARG_MODE = "arg_mode";// which mode the meals fragment shuold run in either CATEGORY or SEARCH

    public static final String ARG_TITLE = "arg_title";// the title shown in the toolbar of the meals fragment

    public static final String ARG_DATE_MILLIS = "arg_date_millis";// midnight utc millis of the planned date carried trhough the add meal flow so the eventual save knows which date the meal goes on
}
