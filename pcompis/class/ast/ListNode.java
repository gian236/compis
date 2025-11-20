package ast;

import java.util.ArrayList;
import java.util.List;

public class ListNode<T extends ASTNode> extends ASTNode {
    private ArrayList<T> elements = new ArrayList<>();

    public void add(T element) {
        if (element != null) {
            elements.add(element);
        }
    }

    public void addFirst(T element) {
        if (element != null) {
            elements.add(0, element);
        }
    }

    public List<T> getElements() {
        return elements;
    }

    @Override
    public String toDot(int[] counter) {
        StringBuilder sb = new StringBuilder();
        // Solo concatena el toDot de cada elemento, sin crear un nodo propio
        for (T element : elements) {
            if (element != null) {
                sb.append(element.toDot(counter));
            }
        }
        return sb.toString();
    }
}