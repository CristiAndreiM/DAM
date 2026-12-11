package ro.ase.lab;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// Cerinta 6: parsarea JSON-ului de pe jsonkeeper
public class ZborParser {
    private static final String AEROPORT = "aeroport";
    private static final String ZBORURI = "zboruri";
    private static final String COD = "cod";
    private static final String DESTINATIE = "destinatie";
    private static final String NR_LOCURI = "nrLocuri";
    private static final String DETALII = "detalii";
    private static final String COMPANIE = "companie";
    private static final String PRET = "pret";
    private static final String INTERNATIONAL = "international";

    // radacina JSON-ului e un OBIECT { ... }, nu un array
    public static String parsareAeroport(String json) throws JSONException {
        JSONObject radacina = new JSONObject(json);
        return radacina.getString(AEROPORT);
    }

    public static List<Zbor> parsareJson(String json) throws JSONException {
        JSONObject radacina = new JSONObject(json);
        JSONArray jsonArray = radacina.getJSONArray(ZBORURI);
        return parsareZboruri(jsonArray);
    }

    private static List<Zbor> parsareZboruri(JSONArray jsonArray) throws JSONException {
        List<Zbor> zboruri = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            zboruri.add(parsareZbor(jsonArray.getJSONObject(i)));
        }
        return zboruri;
    }

    private static Zbor parsareZbor(JSONObject jsonObject) throws JSONException {
        // DEBUGGER: pune breakpoint pe linia de mai jos si urmareste variabila "cod"
        String cod = jsonObject.getString(COD);
        String destinatie = jsonObject.getString(DESTINATIE);
        int nrLocuri = jsonObject.getInt(NR_LOCURI);

        // obiectul imbricat "detalii"
        JSONObject detalii = jsonObject.getJSONObject(DETALII);
        String companie = detalii.getString(COMPANIE);
        double pret = detalii.getDouble(PRET);
        boolean international = detalii.getBoolean(INTERNATIONAL);

        return new Zbor(cod, destinatie, companie, nrLocuri, pret, international);
    }
}
