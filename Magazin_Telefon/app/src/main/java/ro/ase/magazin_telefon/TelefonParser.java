package ro.ase.magazin_telefon;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TelefonParser {
    public static List<Telefon> parsareJSON(String json) {
        try {
            JSONObject rootObject = new JSONObject(json);
            JSONArray jsonArray = rootObject.getJSONArray("telefoane");
            return parsareTelefoane(jsonArray);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Telefon> parsareTelefoane(JSONArray jsonArray) throws JSONException {
        List<Telefon> listaTelefoane = new ArrayList<Telefon>();
        for(int i = 0; i < jsonArray.length(); i++) {
            listaTelefoane.add(parsareTelefon(jsonArray.getJSONObject(i)));
        }
        return listaTelefoane;
    }

    public static Telefon parsareTelefon(JSONObject jsonObject) throws JSONException {
        String marca = jsonObject.getString("marca");
        String model = jsonObject.getString("model");
        Double pret = jsonObject.getDouble("pret");

        JSONObject stocObject = jsonObject.getJSONObject("stoc");
        int cantitate = stocObject.getInt("cantitate");
        boolean second = stocObject.getBoolean("second");

        return new Telefon(marca, model, pret, cantitate, second);
    }
}
