// SIGSOP-Lab · mejoras progresivas (la aplicación funciona sin JavaScript).
// Se carga como archivo propio porque la política CSP prohíbe scripts en línea.
document.addEventListener('DOMContentLoaded', function () {
  // Botón «Imprimir / Guardar como PDF» del reporte.
  document.querySelectorAll('[data-imprimir]').forEach(function (b) {
    b.addEventListener('click', function () { window.print(); });
  });
  // Confirmación de acciones irreversibles (cerrar solicitud, dar de baja).
  document.querySelectorAll('[data-confirmar]').forEach(function (b) {
    b.addEventListener('click', function (e) {
      if (!window.confirm(b.getAttribute('data-confirmar'))) { e.preventDefault(); }
    });
  });
  // Filtro de estado que se aplica al cambiar la selección.
  document.querySelectorAll('[data-autoenviar]').forEach(function (s) {
    s.addEventListener('change', function () { s.form.submit(); });
  });
  // En «Nueva solicitud», mostrar solo los equipos del laboratorio elegido.
  var lab = document.getElementById('laboratorio');
  var equipo = document.getElementById('equipo');
  if (lab && equipo && equipo.querySelector('optgroup[data-laboratorio]')) {
    var filtrar = function () {
      equipo.querySelectorAll('optgroup[data-laboratorio]').forEach(function (g) {
        var visible = !lab.value || g.getAttribute('data-laboratorio') === lab.value;
        g.hidden = !visible; g.disabled = !visible;
        if (!visible && g.contains(equipo.selectedOptions[0])) { equipo.value = ''; }
      });
    };
    lab.addEventListener('change', filtrar);
    filtrar();
  }
});
