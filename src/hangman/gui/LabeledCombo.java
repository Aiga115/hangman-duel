package hangman.gui;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import java.awt.Component;
import java.util.function.Function;

/** A drop-down list of any type, with a readable label for each choice. */
public class LabeledCombo<T> extends JComboBox<T> {
    public LabeledCombo(T[] choices, Function<T, String> label) {
        super(choices);
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value != null) {
                    @SuppressWarnings("unchecked")   // the list only holds T
                    T choice = (T) value;
                    setText(label.apply(choice));
                }
                return this;
            }
        });
    }

    public T getChoice() {
        return getItemAt(getSelectedIndex());
    }
}
