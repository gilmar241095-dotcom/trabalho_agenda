package com.example.agenda;

import com.example.agenda.model.Cliente;
import com.example.agenda.model.Endereco;
import com.example.agenda.service.ClienteService;
import com.example.agenda.service.EnderecoService;
import com.example.agenda.util.HibernateUtil;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.Optional;

public class MainApp {
    public static void main(String[] args) {
        try {
            String cep = JOptionPane.showInputDialog(null, "Informe o CEP (somente números):");
            if (cep == null || cep.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "CEP não informado. Saindo."); 
                HibernateUtil.shutdown();
                return;
            }
            cep = cep.replaceAll("[^0-9]", ""); // normalize
            EnderecoService enderecoService = new EnderecoService();
            Optional<Endereco> opt = enderecoService.findByCep(cep);
            Endereco endereco;
            if (opt.isPresent()) {
                endereco = opt.get();
                JOptionPane.showMessageDialog(null, "CEP encontrado no banco: " + endereco.getCep() + " - " + endereco.getLogradouro());
            } else {
                JOptionPane.showMessageDialog(null, "CEP não encontrado no banco. Consultando ViaCEP..."); 
                endereco = consultaViaCep(cep);
                if (endereco == null) {
                    JOptionPane.showMessageDialog(null, "ViaCEP não retornou dados válidos para o CEP informado."); 
                    HibernateUtil.shutdown();
                    return;
                }
                endereco.setCriadoEm(LocalDateTime.now());
                enderecoService.save(endereco);
                JOptionPane.showMessageDialog(null, "Endereço criado e salvo com sucesso no banco.");
            }

            // cadastrar cliente associado
            String nome = JOptionPane.showInputDialog(null, "Nome do cliente:"); 
            String email = JOptionPane.showInputDialog(null, "Email do cliente:"); 
            if (nome != null && !nome.trim().isEmpty()) {
                Cliente cliente = new Cliente();
                cliente.setNome(nome);
                cliente.setEmail(email);
                cliente.setEndereco(endereco);
                ClienteService clienteService = new ClienteService();
                clienteService.save(cliente);
                JOptionPane.showMessageDialog(null, "Cliente cadastrado com sucesso!"); 
            } else {
                JOptionPane.showMessageDialog(null, "Nome não informado. Cliente não cadastrado."); 
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Ocorreu um erro: " + e.getMessage());
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static Endereco consultaViaCep(String cep) {
        try {
            URL url = new URL("https://viacep.com.br/ws/" + cep + "/json/"); 
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            if (conn.getResponseCode() != 200) {
                return null;
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                Gson gson = new Gson();
                JsonObject obj = gson.fromJson(sb.toString(), JsonObject.class);
                if (obj.has("erro") && obj.get("erro").getAsBoolean()) return null;
                Endereco e = new Endereco();
                e.setCep(obj.has("cep") ? obj.get("cep").getAsString().replaceAll("[^0-9]", "") : cep);
                e.setLogradouro(obj.has("logradouro") ? obj.get("logradouro").getAsString() : null);
                e.setComplemento(obj.has("complemento") ? obj.get("complemento").getAsString() : null);
                e.setBairro(obj.has("bairro") ? obj.get("bairro").getAsString() : null);
                e.setCidade(obj.has("localidade") ? obj.get("localidade").getAsString() : null);
                e.setEstado(obj.has("uf") ? obj.get("uf").getAsString() : null);
                return e;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
