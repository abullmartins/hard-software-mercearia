/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.com.hardsoftware.mercearia.control;

import br.com.hardsoftware.mercearia.dao.CaixaDao;
import br.com.hardsoftware.mercearia.dao.VendaDao;
import br.com.hardsoftware.mercearia.model.Caixa;
import br.com.hardsoftware.mercearia.model.Funcionario;
import br.com.hardsoftware.mercearia.model.Produto;
import br.com.hardsoftware.mercearia.model.Venda;
import br.com.hardsoftware.mercearia.relatorios.Html;
import br.com.hardsoftware.mercearia.view.TelaVenda;
import java.awt.Desktop;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import javax.swing.JOptionPane;

/**
 *
 * @author alyssonkelvim
 */
public class CaixaControle {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(CaixaControle.class);

    private static Caixa caixa;
    private static String status = "Fechado";
    
    public static String getStatus(){
        return status;
    }
    
    public static Calendar abrirCaixa(Funcionario f){
        caixa = new Caixa();
        Calendar c = Calendar.getInstance();
        caixa.setFuncionario(f);
        caixa.setDataAbertura(c);
        status = "Aberto";
        return c;
    }
    
    public static Venda fecharVenda(Venda v){
        // Sem caixa aberto a venda era gravada no banco e so depois falhava, ficando fora do caixa.
        if (caixa == null || !"Aberto".equals(status)) {
            LOG.warn("Venda recusada: nao ha caixa aberto");
            JOptionPane.showMessageDialog(null, "Abra o caixa antes de registrar a venda.", "Caixa fechado", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try{
            VendaDao vd = new VendaDao();
            v = vd.insertVenda(v);
            if (v == null) {
                LOG.error("Erro ao registrar a venda: insertVenda retornou null");
                JOptionPane.showMessageDialog(null, "Erro ao registrar a venda. Tente novamente.", "Erro", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            double fluxo = v.getValorTotal();
            caixa.setValor(caixa.getValor() + fluxo);
            return v;
        }catch(Exception e){
            LOG.error("Erro ao fechar venda", e);
            return null;
        }
    }
    
    public static void abrirVenda(){
        TelaVenda.inciar();
    }
    
    /** Acesso ao banco usado no fechamento. Separado para os testes simularem falhas sem MySQL. */
    interface RegistroCaixa {
        double ultimoSaldo() throws SQLException;
        boolean gravar(Caixa c) throws SQLException;
    }

    private static final RegistroCaixa BANCO = new RegistroCaixa() {
        @Override
        public double ultimoSaldo() throws SQLException {
            return CaixaDao.getUltimoSaldo();
        }

        @Override
        public boolean gravar(Caixa c) throws SQLException {
            return CaixaDao.insert(c);
        }
    };

    public static boolean fecharCaixa(ArrayList<Venda> listaVenda){
        return fecharCaixa(listaVenda, BANCO);
    }

    /**
     * Fecha o caixa e devolve true somente se o banco gravou. Se falhar, o caixa continua
     * "Aberto" com o mesmo valor, para o operador poder tentar de novo.
     */
    static boolean fecharCaixa(ArrayList<Venda> listaVenda, RegistroCaixa registro){
        if (caixa == null || !"Aberto".equals(status)) {
            LOG.warn("Fechamento ignorado: nao ha caixa aberto");
            return false;
        }
        try {
            caixa.setSaldo(registro.ultimoSaldo() + caixa.getValor());
            caixa.setDataFechamento(Calendar.getInstance());
            caixa.setVendas(listaVenda);
            if (!registro.gravar(caixa)) {
                return false;
            }
        } catch (SQLException ex) {
            LOG.error("Erro ao fechar o caixa", ex);
            return false;
        }
        status = "Fechado";
        return true;
    }
    
    public static void gerarHtml (ArrayList<Caixa> lista ){
        String html = Html.geradorHtmlListaCaixa(lista);
        try {
            // O try fecha o arquivo mesmo se a gravacao falhar no meio.
            try (FileWriter fl = new FileWriter("relatorio_lista_caixa.html", java.nio.charset.StandardCharsets.UTF_8)) {
                fl.append(html);
            }
            
            Desktop desktop = null;  
            desktop = Desktop.getDesktop();  
            File fl2 = new File("relatorio_lista_caixa.html");
            desktop.open(fl2);
            
        } catch (IOException ex) {
            LOG.error("Erro ao gerar o relatorio de caixas", ex);
        }
    }
}
