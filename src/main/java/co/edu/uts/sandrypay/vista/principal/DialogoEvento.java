package co.edu.uts.sandrypay.vista.principal;

import co.edu.uts.sandrypay.excepciones.SandryPayException;
import co.edu.uts.sandrypay.excepciones.ValidacionException;
import co.edu.uts.sandrypay.modelo.CategoriaEvento;
import co.edu.uts.sandrypay.modelo.Evento;
import co.edu.uts.sandrypay.modelo.EventoConDUTS;
import co.edu.uts.sandrypay.modelo.EventoGeneral;
import co.edu.uts.sandrypay.util.Validador;
import co.edu.uts.sandrypay.vista.Tema;
import co.edu.uts.sandrypay.vista.componentes.Formulario;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;

/**
 * Formulario para crear o editar un evento (administrador).
 * Si los datos no son válidos muestra el error y vuelve a abrir el formulario con lo escrito.
 */
final class DialogoEvento {

    private DialogoEvento() {
    }

    /** Muestra el formulario. Devuelve el evento creado/editado o null si se canceló. */
    static Evento mostrar(Component padre, Evento existente) {
        boolean nuevo = existente == null;
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Evento general", "Evento con DUTS"});
        JTextField nombre = Tema.campo("Nombre del evento");
        JTextField descripcion = Tema.campo("¿De qué se trata?");
        JTextField lugar = Tema.campo("Ej: Auditorio mayor");
        JComboBox<CategoriaEvento> categoria = new JComboBox<>(CategoriaEvento.values());
        JSpinner fecha = new JSpinner(new SpinnerDateModel());
        fecha.setEditor(new JSpinner.DateEditor(fecha, "dd/MM/yyyy HH:mm"));
        JSpinner cupo = new JSpinner(new SpinnerNumberModel(30, 1, 5000, 5));
        JTextField recompensa = Tema.campo("Ej: 20");
        JTextField requisito = Tema.campo("Ej: Asistir a toda la jornada");
        JCheckBox activo = new JCheckBox("Evento activo (visible para los estudiantes)", true);
        for (JComponent c : new JComponent[]{tipo, categoria, fecha, cupo}) {
            c.setPreferredSize(new Dimension(200, 40));   // misma altura que los campos de texto
        }

        if (nuevo) {
            fecha.setValue(Date.from(LocalDateTime.now().plusDays(7).withHour(9).withMinute(0)
                    .atZone(ZoneId.systemDefault()).toInstant()));
        } else {
            tipo.setSelectedIndex(existente.otorgaDUTS() ? 1 : 0);
            tipo.setEnabled(false);   // el tipo no se cambia al editar
            nombre.setText(existente.getNombre());
            descripcion.setText(existente.getDescripcion());
            lugar.setText(existente.getLugar());
            categoria.setSelectedItem(existente.getCategoria());
            fecha.setValue(Date.from(existente.getFechaHora().atZone(ZoneId.systemDefault()).toInstant()));
            cupo.setValue(existente.getCupoMaximo());
            activo.setSelected(existente.isActivo());
            if (existente instanceof EventoConDUTS e) {
                recompensa.setText(e.getRecompensa().toPlainString());
                requisito.setText(e.getRequisito());
            }
        }
        Runnable actualizarCampos = () -> {
            boolean conDuts = tipo.getSelectedIndex() == 1;
            recompensa.setEnabled(conDuts);
            requisito.setEnabled(conDuts);
        };
        tipo.addActionListener(e -> actualizarCampos.run());
        actualizarCampos.run();

        Formulario form = new Formulario()
                .fila("Tipo de evento", tipo, "Categoría", categoria)
                .campo("Nombre", nombre)
                .campo("Descripción", descripcion)
                .fila("Lugar", lugar, "Fecha y hora", fecha)
                .fila("Cupo máximo", cupo, "Recompensa (DUTS)", recompensa)
                .campo("Requisito para ganar los DUTS", requisito);
        if (!nuevo) {
            form.componente(activo, 0);
        }
        form.setPreferredSize(new Dimension(520, form.getPreferredSize().height));

        while (true) {
            int opcion = JOptionPane.showConfirmDialog(padre, form, nuevo ? "Nuevo evento" : "Editar evento",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                LocalDateTime cuando = LocalDateTime.ofInstant(((Date) fecha.getValue()).toInstant(),
                        ZoneId.systemDefault());
                int cupos = (Integer) cupo.getValue();
                CategoriaEvento cat = (CategoriaEvento) categoria.getSelectedItem();
                if (nuevo) {
                    if (cuando.isBefore(LocalDateTime.now())) {
                        throw new ValidacionException("La fecha del evento debe ser futura.");
                    }
                    return tipo.getSelectedIndex() == 1
                            ? new EventoConDUTS(nombre.getText(), descripcion.getText(), lugar.getText(), cat,
                                    cuando, cupos, Validador.montoDesdeTexto(recompensa.getText()),
                                    requisito.getText())
                            : new EventoGeneral(nombre.getText(), descripcion.getText(), lugar.getText(), cat,
                                    cuando, cupos);
                }
                existente.setNombre(nombre.getText());
                existente.setDescripcion(descripcion.getText());
                existente.setLugar(lugar.getText());
                existente.setCategoria(cat);
                existente.setFechaHora(cuando);
                existente.setCupoMaximo(cupos);
                existente.setActivo(activo.isSelected());
                if (existente instanceof EventoConDUTS e) {
                    e.setRecompensa(Validador.montoDesdeTexto(recompensa.getText()));
                    e.setRequisito(requisito.getText());
                }
                return existente;
            } catch (SandryPayException ex) {
                Tema.error(padre, ex.getMessage());
            }
        }
    }
}
