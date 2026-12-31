package br.com.hardsoftware.mercearia.model;

public class Cliente{
	
	private int codCliente;
	private String situacaoCliente;
	private String nmCliente;
	private String cpfCliente;
	private String dtNascCliente;
	private String endereco;
	private String emailCliente;
	private char sexoCliente;
	private String rg;
	private Cidade cidadeCliente;
	private String telefoneCliente;
	private String celularCliente;
        private String cepCliente;

    
    public String toString(){
        return nmCliente;
    }
    
    public String getCepCliente() {
        return cepCliente;
    }

    public void setCepCliente(String cepCliente) {
        this.cepCliente = cepCliente;
    }
	
    public String getTelefoneCliente() {
    	return telefoneCliente;
    }
    public void setTelefoneCliente(String telefoneCliente) {
    	this.telefoneCliente = telefoneCliente;
    }
    public String getCelularCliente() {
    	return celularCliente;
    }
    public void setCelularCliente(String celularCliente) {
    	this.celularCliente = celularCliente;
    }
    public String getRg() {
            	return rg;
    }
    public void setRg(String rg) {
    	this.rg = rg;
    }
    public int getCodCliente() {
           	return codCliente;
    }
    public Cidade getCidadeCliente() {
    	return cidadeCliente;
    }
    public void setCidadeCliente(Cidade cidadeCliente) {
    	this.cidadeCliente = cidadeCliente;
    }
    public String getNmCliente() {
    	return nmCliente;
    }
    public void setNmCliente(String nmCliente) {
           	this.nmCliente = nmCliente;
    }
    public String getCpfCliente() {
        return cpfCliente;
    }
    public boolean setCpfCliente(String cpfCliente) {
        if(validaCpf(cpfCliente)){
            this.cpfCliente = cpfCliente;
            return true;
        }
        else{
            return false;
        }
    }
    public String getDtNascCliente() {
	return dtNascCliente;
    }
    public void setDtNascCliente(String date) {
    	this.dtNascCliente = date;
    }
    public String getEndereco() {
	return endereco;
    }
    public void setEndereco(String endereco) {
    	this.endereco = endereco;
    }
    public String getEmailCliente() {
    	return emailCliente;
    }
    public void setEmailCliente(String emailCliente) {
    	this.emailCliente = emailCliente;
    }
    public char getSexoCliente() {
    	return sexoCliente;
    }
    public void setSexoCliente(char sexoCliente) {
    	this.sexoCliente = sexoCliente;
    }
    public void setCodCliente(int codCliente) {
    	this.codCliente = codCliente;
    }
    public String getSituacaoCliente() {
    	return situacaoCliente;
    }
    public void setSituacaoCliente(String situacaoCliente) {
    	this.situacaoCliente = situacaoCliente;
    }
        
    public static  boolean validaCpf (String cpf ){
        
        try{
            String strCpf ="";
            for (int i = 0; i < 14 ; i++) {

               if(i == 3 || i ==7 || i == 11){

               }else {
                   strCpf += cpf.charAt(i);
               }
           }

          int     d1, d2;
          int     digito1, digito2, resto;
          int     digitoCPF;
          String  nDigResult;

          d1 = d2 = 0;
          digito1 = digito2 = resto = 0;

          for (int nCount = 1; nCount < strCpf.length() -1; nCount++)
          {
             digitoCPF = Integer.valueOf (strCpf.substring(nCount -1, nCount)).intValue();

             //multiplique a ultima casa por 2 a seguinte por 3 a seguinte por 4 e assim por diante.
             d1 = d1 + ( 11 - nCount ) * digitoCPF;

             //para o segundo digito repita o procedimento incluindo o primeiro digito calculado no passo anterior.
             d2 = d2 + ( 12 - nCount ) * digitoCPF;
          };

          //Primeiro resto da divisão por 11.
          resto = (d1 % 11);

          //Se o resultado for 0 ou 1 o digito é 0 caso contrário o digito é 11 menos o resultado anterior.
          if (resto < 2)
             digito1 = 0;
          else
             digito1 = 11 - resto;

          d2 += 2 * digito1;

          //Segundo resto da divisão por 11.
          resto = (d2 % 11);

          //Se o resultado for 0 ou 1 o digito é 0 caso contrário o digito é 11 menos o resultado anterior.
          if (resto < 2)
             digito2 = 0;
          else
             digito2 = 11 - resto;

          //Digito verificador do CPF que está sendo validado.
          String nDigVerific = strCpf.substring (strCpf.length()-2, strCpf.length());

          //Concatenando o primeiro resto com o segundo.
          nDigResult = String.valueOf(digito1) + String.valueOf(digito2);

          //comparar o digito verificador do cpf com o primeiro resto + o segundo resto.
          return nDigVerific.equals(nDigResult);
        }
        catch(Exception e){
            return false;
        }
   }

	
}
