package com.example.ep_francoavaro_20_11_2025_u4;

import android.os.Bundle;
import android.os.StrictMode;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText edtNombreEmpresa, edtTelefonosEmpresa, edtDomicilioEmpresa, edtObservacionesEmpresa, edtContactoEmpresa, edtAbreviaturaEmpresa;
    Button btnGuardarProducto;
    ListView lvEmpresas;
    DBHelper db;
    ArrayList<Empresa> listaEmpresas;

    String apiUrl = "http://apijobs.somee.com/api/Empresas";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());

        btnGuardarProducto = findViewById(R.id.btnGuardarProducto);
        edtNombreEmpresa = findViewById(R.id.edtEmpresa);
        edtTelefonosEmpresa = findViewById(R.id.edtTelefonos);
        edtDomicilioEmpresa = findViewById(R.id.edtDomicilio);
        edtObservacionesEmpresa = findViewById(R.id.edtObservaciones);

        lvEmpresas = findViewById(R.id.lvEmpresas);

        db = new DBHelper(this);

        cargarEmpresas();

        btnGuardarProducto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                agregarEmpresa();
            }
        });
    }

    private void cargarEmpresas() {
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder respuesta = new StringBuilder();

            String linea;

            while ((linea = reader.readLine()) != null)
            {
                respuesta.append(linea);
            }

            JSONArray array = new JSONArray(respuesta.toString());

            for (int i = 0; i < array.length(); i++)
            {
                JSONObject obj = array.getJSONObject(i);

                Empresa e = new Empresa();

                e.setId(obj.optInt("idEmpresa", 0));
                e.setNombre(obj.optString("nombre", "Sin nombre"));
                e.setTelefonos(obj.optString("telefonos", "Sin telefonos"));
                e.setDomicilio(obj.optString("domicilio", "Sin domicilio"));
                e.setObservaciones(obj.optString("observaciones", "Sin observaciones"));
                e.setContacto(obj.optString("contacto", "Sin contacto"));
                e.setAbreviatura(obj.optString("abreviatura", "Sin abreviatura"));

                listaEmpresas.add(e);
            }

            EmpresaAdapter adapter = new EmpresaAdapter(this, listaEmpresas);
            lvEmpresas.setAdapter(adapter);
        } catch (Exception e)
        {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void agregarEmpresa() {
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            con.setDoOutput(true);

            JSONObject nuevo = new JSONObject();
            nuevo.put("idEmpresa", 1);
            nuevo.put("nombre", edtNombreEmpresa.getText().toString());
            nuevo.put("telefonos", edtTelefonosEmpresa.getText().toString());
            nuevo.put("domicilio", edtDomicilioEmpresa.getText().toString());
            nuevo.put("observaciones", edtObservacionesEmpresa.getText().toString());
            nuevo.put("abreviatura", edtAbreviaturaEmpresa.getText().toString());

            con.getOutputStream().write(nuevo.toString().getBytes());

            int respuesta = con.getResponseCode();
            if (respuesta == HttpURLConnection.HTTP_OK || respuesta == HttpURLConnection.HTTP_CREATED) {
                Toast.makeText(this, "Empresa agregado", Toast.LENGTH_SHORT).show();
                Empresa nuevaEmpresa = new Empresa();
                boolean exito = db.insertarEmpresa(nuevaEmpresa);

                if (exito){
                    Toast.makeText(MainActivity.this, "Empresa Guardado", Toast.LENGTH_SHORT);
                    limpiarCampos();
                    cargarEmpresas();
                } else {
                    Toast.makeText(MainActivity.this, "Error al guardar", Toast.LENGTH_SHORT);
                }

            } else {
                Toast.makeText(this, "Error al agregar: " + respuesta, Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void limpiarCampos() {
        edtNombreEmpresa.setText("");
        edtTelefonosEmpresa.setText("");
        edtDomicilioEmpresa.setText("");
        edtObservacionesEmpresa.setText("");
        edtContactoEmpresa.setText("");
        edtAbreviaturaEmpresa.setText("");
        btnGuardarProducto.setText("Guardar Empresa");
    }
}