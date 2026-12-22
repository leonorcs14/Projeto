
package backend;
public interface Identificavel { 
    int getId(); 
}
//interface que define um contrato para objetos que possuem um identificador único, garantindo que qualquer
// classe que implemente esta interface terá um método getId() para obter esse identificador. 
//não tem implementação, apenas define o método getId() que deve ser implementado pelas classes que implementam esta interface
