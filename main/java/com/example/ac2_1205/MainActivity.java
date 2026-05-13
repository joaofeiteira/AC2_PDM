package com.example.ac2_1205;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    // Referência para o banco de dados Firebase Firestore
    private FirebaseFirestore db;

    // Componentes de interface (UI)
    private EditText editTextNomeReceita, editTextTempo, editTextIngredientes;
    private Spinner spnCategoria, spnFiltro, spnDificuldade;
    private CheckBox checkBoxFavorito;
    private RecyclerView recyclerReceitas;

    // Lista local que armazena as receitas vindas do Firebase
    private List<Receita> listareceitas = new ArrayList<>();

    // Adapter responsável por converter a lista de objetos Receita em itens visíveis na tela
    private ReceitaAdapter adapter;

    // Variável para controlar se estamos editando uma receita existente ou criando uma nova
    private Receita receitaEditando = null;

    // Opções de texto para os componentes de seleção (Spinner)
    private final String[] categorias = {"Doces", "Salgados", "Massas", "Bebidas", "Sobremesas"};
    private final String[] dificuldades = {"Facil", "Média", "Dificil"};
    private final String[] filtros = {"Todas", "Favoritos", "Doces", "Salgados", "Massas", "Bebidas", "Sobremesas"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Habilita o design de borda a borda (tela cheia)
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Ajusta o padding para não sobrepor as barras do sistema (status e navegação)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializa a instância do Firebase Firestore
        db = FirebaseFirestore.getInstance();

        // Faz a ligação entre as variáveis Java e os elementos definidos no XML (layout)
        editTextNomeReceita = findViewById(R.id.editTextNomeReceita);
        editTextTempo = findViewById(R.id.editTextTempo);
        editTextIngredientes = findViewById(R.id.editTextIngredientes);
        spnCategoria = findViewById(R.id.spnCategoria);
        spnDificuldade = findViewById(R.id.spnDificuldade);
        checkBoxFavorito = findViewById(R.id.checkBoxFavorito);
        spnFiltro = findViewById(R.id.spnFiltro);

        // Configuração do RecyclerView (Lista de receitas)
        recyclerReceitas = findViewById(R.id.recyclerReceitas);
        recyclerReceitas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReceitaAdapter(listareceitas);
        recyclerReceitas.setAdapter(adapter);

        // Preenche os Spinners
        spnCategoria.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categorias));
        spnDificuldade.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dificuldades));
        spnFiltro.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filtros));

        // Define a ação de clique no botão "Salvar"
        findViewById(R.id.btnSalvar).setOnClickListener(v -> salvarReceita());

        // Define um "ouvinte" para quando o usuário mudar o filtro
        spnFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarReceitas();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Define a ação para quando o usuário clica em um item da lista para editar
        adapter.setOnItemClickListener(receita -> {
            editTextNomeReceita.setText(receita.getNome());
            editTextTempo.setText(String.valueOf(receita.getTempo()));
            editTextIngredientes.setText(receita.getIngredientes());
            checkBoxFavorito.setChecked(receita.isFavorito());

            for (int i = 0; i < categorias.length; i++) {
                if (categorias[i].equals(receita.getCategoria())) {
                    spnCategoria.setSelection(i);
                    break;
                }
            }

            for (int i = 0; i < dificuldades.length; i++) {
                if (dificuldades[i].equals(receita.getDificuldade())) {
                    spnDificuldade.setSelection(i);
                    break;
                }
            }

            receitaEditando = receita;
            ((Button) findViewById(R.id.btnSalvar)).setText("Atualizar Receita");
        });

        // Carrega as receitas pela primeira vez
        carregarReceitas();
    }

    private void carregarReceitas() {
        String filtroSelecionado = spnFiltro.getSelectedItem() != null ? spnFiltro.getSelectedItem().toString() : "Todas";

        Query query = db.collection("receita");

        if (filtroSelecionado.equals("Favoritos")) {
            query = query.whereEqualTo("favorito", true);
        } else if (!filtroSelecionado.equals("Todas")) {
            query = query.whereEqualTo("categoria", filtroSelecionado);
        }

        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            listareceitas.clear();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Receita r = doc.toObject(Receita.class);
                r.setId(doc.getId());
                listareceitas.add(r);
            }
            adapter.notifyDataSetChanged();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Erro ao carregar receitas: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void limparCampos() {
        editTextNomeReceita.setText("");
        editTextTempo.setText("");
        editTextIngredientes.setText("");
        checkBoxFavorito.setChecked(false);
        spnCategoria.setSelection(0);
        spnDificuldade.setSelection(0);
        receitaEditando = null;
        ((Button) findViewById(R.id.btnSalvar)).setText("Salvar Receita");
    }

    private void salvarReceita() {
        String nome = editTextNomeReceita.getText().toString().trim();
        String tempoStr = editTextTempo.getText().toString().trim();
        String ingredientes = editTextIngredientes.getText().toString().trim();
        String categoria = spnCategoria.getSelectedItem().toString();
        String dificuldade = spnDificuldade.getSelectedItem().toString();
        boolean favorito = checkBoxFavorito.isChecked();

        if (nome.isEmpty() || tempoStr.isEmpty() || ingredientes.isEmpty()) {
            Toast.makeText(this, "Nome, Tempo e Ingredientes são obrigatórios!", Toast.LENGTH_LONG).show();
            return;
        }

        int tempo;
        try {
            tempo = Integer.parseInt(tempoStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Tempo deve ser um número!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (receitaEditando == null) {
            Receita receita = new Receita(null, nome, categoria, tempo, ingredientes, dificuldade, favorito);
            db.collection("receita").add(receita).addOnSuccessListener(doc -> {
                receita.setId(doc.getId());
                Toast.makeText(this, "Receita salva!", Toast.LENGTH_SHORT).show();
                limparCampos();
                carregarReceitas();
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Erro ao salvar: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
        } else {
            receitaEditando.setNome(nome);
            receitaEditando.setCategoria(categoria);
            receitaEditando.setTempo(tempo);
            receitaEditando.setIngredientes(ingredientes);
            receitaEditando.setDificuldade(dificuldade);
            receitaEditando.setFavorito(favorito);

            db.collection("receita").document(receitaEditando.getId())
                    .set(receitaEditando)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Receita atualizada!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                        carregarReceitas();
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Erro ao atualizar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }
}
