package com.foodis.recipies.data.model;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class MealDetailsDto {   // full recipe details from lookup.php most fields are straightforward but the ingredients are weird themealdb uses 20 seperate strIngredient1 through strIngredient20 fields and 20 matching strMeasure fields instead of a proper list getIngredients deals with that by zipping the two arrays and skipping empty slots so the fragment never has to think about the 20 field thing

    // basic metadata it matches the json keys directly

    @SerializedName("idMeal")
    private String idMeal;
    @SerializedName("strMeal")
    private String strMeal;
    @SerializedName("strMealThumb")
    private String strMealThumb;
    @SerializedName("strCategory")
    private String strCategory;
    @SerializedName("strArea")
    private String strArea;
    @SerializedName("strInstructions")
    private String strInstructions;
    @SerializedName("strSource")
    private String strSource;// public recipe page if the recipe came from a website
    @SerializedName("strYoutube")
    private String strYoutube;// youtube link if there is one not rendered currently

    // ingredient name fields 1 through 20 gson populates any that have matching json keys and the rest are null

    @SerializedName("strIngredient1")  private String strIngredient1;
    @SerializedName("strIngredient2")  private String strIngredient2;
    @SerializedName("strIngredient3")  private String strIngredient3;
    @SerializedName("strIngredient4")  private String strIngredient4;
    @SerializedName("strIngredient5")  private String strIngredient5;
    @SerializedName("strIngredient6")  private String strIngredient6;
    @SerializedName("strIngredient7")  private String strIngredient7;
    @SerializedName("strIngredient8")  private String strIngredient8;
    @SerializedName("strIngredient9")  private String strIngredient9;
    @SerializedName("strIngredient10") private String strIngredient10;
    @SerializedName("strIngredient11") private String strIngredient11;
    @SerializedName("strIngredient12") private String strIngredient12;
    @SerializedName("strIngredient13") private String strIngredient13;
    @SerializedName("strIngredient14") private String strIngredient14;
    @SerializedName("strIngredient15") private String strIngredient15;
    @SerializedName("strIngredient16") private String strIngredient16;
    @SerializedName("strIngredient17") private String strIngredient17;
    @SerializedName("strIngredient18") private String strIngredient18;
    @SerializedName("strIngredient19") private String strIngredient19;
    @SerializedName("strIngredient20") private String strIngredient20;

    // measure fields 1 through 20 paired by index with the ingredient fields above

    @SerializedName("strMeasure1")  private String strMeasure1;
    @SerializedName("strMeasure2")  private String strMeasure2;
    @SerializedName("strMeasure3")  private String strMeasure3;
    @SerializedName("strMeasure4")  private String strMeasure4;
    @SerializedName("strMeasure5")  private String strMeasure5;
    @SerializedName("strMeasure6")  private String strMeasure6;
    @SerializedName("strMeasure7")  private String strMeasure7;
    @SerializedName("strMeasure8")  private String strMeasure8;
    @SerializedName("strMeasure9")  private String strMeasure9;
    @SerializedName("strMeasure10") private String strMeasure10;
    @SerializedName("strMeasure11") private String strMeasure11;
    @SerializedName("strMeasure12") private String strMeasure12;
    @SerializedName("strMeasure13") private String strMeasure13;
    @SerializedName("strMeasure14") private String strMeasure14;
    @SerializedName("strMeasure15") private String strMeasure15;
    @SerializedName("strMeasure16") private String strMeasure16;
    @SerializedName("strMeasure17") private String strMeasure17;
    @SerializedName("strMeasure18") private String strMeasure18;
    @SerializedName("strMeasure19") private String strMeasure19;
    @SerializedName("strMeasure20") private String strMeasure20;

    // getters used by DetailFragment

    public String getIdMeal() {
        return idMeal;
    }

    public String getStrMeal() {
        return strMeal;
    }

    public String getStrMealThumb() {
        return strMealThumb;
    }

    public String getStrCategory() {
        return strCategory;
    }

    public String getStrArea() {
        return strArea;
    }

    public String getStrInstructions() {
        return strInstructions;
    }

    public String getStrSource() {
        return strSource;
    }

    public String getStrYoutube() {
        return strYoutube;
    }

    @NonNull
    public List<Ingredient> getIngredients() {   // turns the 20 field pairs into a clean list it skips any pair where ingredient name is empty cuz thats how themealdb marks unused slots and if measure is null we store empty string so the ui doesnt show null next to an ingredient
        // two parallel arrays so we can loop them by index
        String[] names = {
                strIngredient1, strIngredient2, strIngredient3, strIngredient4, strIngredient5,
                strIngredient6, strIngredient7, strIngredient8, strIngredient9, strIngredient10,
                strIngredient11, strIngredient12, strIngredient13, strIngredient14, strIngredient15,
                strIngredient16, strIngredient17, strIngredient18, strIngredient19, strIngredient20
        };
        String[] measures = {
                strMeasure1, strMeasure2, strMeasure3, strMeasure4, strMeasure5,
                strMeasure6, strMeasure7, strMeasure8, strMeasure9, strMeasure10,
                strMeasure11, strMeasure12, strMeasure13, strMeasure14, strMeasure15,
                strMeasure16, strMeasure17, strMeasure18, strMeasure19, strMeasure20
        };

        List<Ingredient> result = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            // null becomes empty string then trim it which saves a seperate null check below
            String name = names[i] == null ? "" : names[i].trim();
            if (name.isEmpty()) {
                continue;// empty slot this recipe just has fewer than 20 ingredients
            }
            String measure = (i < measures.length && measures[i] != null) ? measures[i].trim() : "";
            result.add(new Ingredient(name, measure));
        }
        return result;
    }
}
