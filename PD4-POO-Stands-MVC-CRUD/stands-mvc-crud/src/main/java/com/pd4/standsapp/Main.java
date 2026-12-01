package com.pd4.standsapp;

import com.pd4.standsapp.controller.EditorialController;
import com.pd4.standsapp.controller.ReservacionController;
import com.pd4.standsapp.controller.StandController;
import com.pd4.standsapp.db.ConexionBD;
import com.pd4.standsapp.exception.EntidadNoEncontradaException;
import com.pd4.standsapp.exception.PersistenciaException;
import com.pd4.standsapp.exception.ReglaNegocioException;
import com.pd4.standsapp.model.Editorial;
import com.pd4.standsapp.model.Mensaje;
import com.pd4.standsapp.model.Reservacion;
import com.pd4.standsapp.model.Stand;
import com.pd4.standsapp.view.ConsolaView;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Punto de entrada: demuestra la conexión a la BD y ejecuta operaciones CRUD
 * completas sobre Stand, Editorial y Reservación, además de probar el manejo de excepciones.
 */
public class Main {

    public static void main(String[] args) {
        ConsolaView vista = new ConsolaView();

        // 1. Prueba de conexión a la base de datos
        vista.mostrarSeccion("1. PRUEBA DE CONEXIÓN JDBC");
        if (!ConexionBD.probarConexion()) {
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.ERROR,
                    "No se pudo conectar a la BD: " + ConexionBD.getUrl()));
            return;
        }
        vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO,
                "Conexión exitosa a MySQL: " + ConexionBD.getUrl()));

        StandController standCtrl = new StandController();
        EditorialController editorialCtrl = new EditorialController();
        ReservacionController reservacionCtrl = new ReservacionController();

        try {
            // 2. Lectura inicial (READ ALL) de las 3 entidades
            vista.mostrarSeccion("2. LECTURA INICIAL DE ENTIDADES (READ ALL)");
            vista.mostrarLista("STANDS", standCtrl.listarStands());
            vista.mostrarLista("EDITORIALES", editorialCtrl.listarEditoriales());
            vista.mostrarLista("RESERVACIONES", reservacionCtrl.listarReservaciones());

            // 3. Operaciones CRUD sobre STAND
            vista.mostrarSeccion("3. OPERACIONES CRUD - ENTIDAD STAND");
            Stand nuevoStand = standCtrl.registrarStand("D-01", "Pabellón Sur",
                    new BigDecimal("10.50"), new BigDecimal("12500.00"));
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO, "CREATE Stand -> " + nuevoStand));

            Stand standLeido = standCtrl.obtenerStandPorId(nuevoStand.getId());
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.INFO, "READ BY ID Stand -> " + standLeido));

            standCtrl.actualizarStand(nuevoStand.getId(), "D-01", "Pabellón Sur VIP",
                    new BigDecimal("12.00"), new BigDecimal("14000.00"));
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO,
                    "UPDATE Stand -> " + standCtrl.obtenerStandPorId(nuevoStand.getId())));

            // 4. Operaciones CRUD sobre EDITORIAL
            vista.mostrarSeccion("4. OPERACIONES CRUD - ENTIDAD EDITORIAL");
            Editorial nuevaEditorial = editorialCtrl.registrarEditorial(
                    "Editorial Anagrama", "España", "contacto@anagrama.example");
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO, "CREATE Editorial -> " + nuevaEditorial));

            Editorial editorialLeida = editorialCtrl.obtenerEditorialPorId(nuevaEditorial.getId());
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.INFO, "READ BY ID Editorial -> " + editorialLeida));

            editorialCtrl.actualizarEditorial(nuevaEditorial.getId(),
                    "Editorial Anagrama S.A.", "España", "info@anagrama.example");
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO,
                    "UPDATE Editorial -> " + editorialCtrl.obtenerEditorialPorId(nuevaEditorial.getId())));

            // 5. Operaciones CRUD sobre RESERVACIÓN (asociando el Stand y la Editorial creados)
            vista.mostrarSeccion("5. OPERACIONES CRUD - ENTIDAD RESERVACIÓN");
            Reservacion nuevaReserva = reservacionCtrl.registrarReservacion(
                    nuevoStand.getId(), nuevaEditorial.getId(), LocalDate.of(2026, 11, 12), "PENDIENTE");
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO, "CREATE Reservación -> " + nuevaReserva));

            reservacionCtrl.actualizarEstadoReservacion(nuevaReserva.getId(), "CONFIRMADA");
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO,
                    "UPDATE Reservación -> " + reservacionCtrl.obtenerReservacionPorId(nuevaReserva.getId())));

            // 6. Prueba de Excepciones Personalizadas
            vista.mostrarSeccion("6. PRUEBA DE EXCEPCIONES DEL SISTEMA");
            try {
                // Dispara ReglaNegocioException (stand ocupado)
                reservacionCtrl.registrarReservacion(
                        nuevoStand.getId(), nuevaEditorial.getId(), LocalDate.now(), "CONFIRMADA");
            } catch (ReglaNegocioException e) {
                vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.INFO, "Excepción capturada -> " + e.getMessage()));
            }

            try {
                // Dispara EntidadNoEncontradaException (ID inexistente)
                standCtrl.obtenerStandPorId(9999);
            } catch (EntidadNoEncontradaException e) {
                vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.INFO, "Excepción capturada -> " + e.getMessage()));
            }

            // 7. Eliminación ordenada (DELETE: primero hija Reservación, luego padres Stand y Editorial)
            vista.mostrarSeccion("7. LIMPIEZA CRUD (DELETE EN ORDEN REFERENCIAL)");
            reservacionCtrl.eliminarReservacion(nuevaReserva.getId());
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO, "DELETE Reservación ID=" + nuevaReserva.getId()));

            standCtrl.eliminarStand(nuevoStand.getId());
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO, "DELETE Stand ID=" + nuevoStand.getId()));

            editorialCtrl.eliminarEditorial(nuevaEditorial.getId());
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.EXITO, "DELETE Editorial ID=" + nuevaEditorial.getId()));

            // 8. Resumen de lógica de negocio
            vista.mostrarSeccion("8. MÉTRICAS DE NEGOCIO");
            vista.mostrarDato("Ingreso potencial total de stands", "$" + standCtrl.ingresoPotencial());
            vista.mostrarDato("Editoriales de España", editorialCtrl.listarPorPais("España").size());
            vista.mostrarDato("Reservaciones confirmadas", reservacionCtrl.listarConfirmadas().size());

        } catch (PersistenciaException | EntidadNoEncontradaException | ReglaNegocioException e) {
            vista.mostrarMensaje(new Mensaje(Mensaje.Tipo.ERROR, e.getMessage()));
        }
    }
}
