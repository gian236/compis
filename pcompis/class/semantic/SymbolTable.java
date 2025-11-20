package semantic;

import java.util.*;

public class SymbolTable {
    private List<Map<String, Symbol>> scopes;
    private int currentScope;

    public SymbolTable() {
        scopes = new ArrayList<>();
        scopes.add(new HashMap<>());  // Scope global (nivel 0)
        currentScope = 0;
    }

    // Entrar a un nuevo scope (función, bloque)
    public void enterScope() {
        currentScope++;
        scopes.add(new HashMap<>());
    }

    // Salir del scope actual
    public void exitScope() {
        if (currentScope > 0) {
            scopes.remove(currentScope);
            currentScope--;
        }
    }

    // Declarar un símbolo en el scope actual
    public boolean declare(Symbol symbol) {
        Map<String, Symbol> current = scopes.get(currentScope);
        if (current.containsKey(symbol.getName())) {
            return false;  // Ya existe en este scope
        }
        current.put(symbol.getName(), symbol);
        return true;
    }

    // Buscar un símbolo (busca en scope actual y padres)
    public Symbol lookup(String name) {
        for (int i = currentScope; i >= 0; i--) {
            Symbol sym = scopes.get(i).get(name);
            if (sym != null) return sym;
        }
        return null;  // No encontrado
    }

    // Buscar solo en el scope actual
    public Symbol lookupCurrent(String name) {
        return scopes.get(currentScope).get(name);
    }

    public int getCurrentScope() {
        return currentScope;
    }

    // Para debugging
    public void printTable() {
        System.out.println("\n=== Symbol Table ===");
        for (int i = 0; i < scopes.size(); i++) {
            System.out.println("Scope " + i + ":");
            for (Symbol sym : scopes.get(i).values()) {
                System.out.println("  " + sym);
            }
        }
        System.out.println("===================\n");
    }
}