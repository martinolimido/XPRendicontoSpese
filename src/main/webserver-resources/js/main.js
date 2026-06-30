jQuery(document).ready(function ($) {
  $("[data-name=cliente], [data-name=luogo]").each(function (index, el) {
    var type = $(this).data("name");
    $(this).autocomplete({
      source: XPRS.rigaAutocomplete + "&type=" + type,
      minLength: 2,
      select: function (event, ui) {
        var $tr = $(this).closest("tr");
        $tr.find("[data-name=luogo]").val(ui.item.luogo);
        $tr.find("[data-name=cliente]").val(ui.item.cliente);
        $tr.find("[data-name=km]").val(ui.item.km);
        $tr.find("[data-name=motivazione]").val(ui.item.motivazione);
      },
    });
  });

  $("[data-ore-giornaliere]").each((i,el) => {
    console.log(el, el.dataset);
    const tipo = el.dataset.oreGiornaliere;
    $(el)
      .next()
      .on("click", (ev) => {
        ev.preventDefault();
        $(el).val(8);
        $(el)
          .closest("tr")
          .find("[data-ore-giornaliere]")
          .each((i2,el2) => {
            if (tipo !== el2.dataset.oreGiornaliere) {
              $(el2).val(0);
            }
          });
        return false;
      });
  });

  jQuery(".datepicker").datepicker();
  jQuery(".riga-datepicker").datepicker({
    beforeShowDay: function (d) {
      const time = d.getTime();
      const inc = XPRS.dateOccupate.includes(time);
      return [!inc, inc ? "occupied" : "", inc ? "Data occupata" : ""];
    },
  });
  jQuery("body").on("click", ".ui-confirm", function (event) {
    var msg = $(this).data("message");
    if (!msg) {
      msg = $(this).attr("title");
    }
    if (!msg) {
      msg = "Procedo?";
    }
    return window.confirm(msg);
  });

  if (location.hash !== "") {
    jQuery('a[href="' + location.hash + '"]').tab("show");
  }
  return jQuery('a[data-toggle="tab"]').on("shown", function (e) {
    location.hash = jQuery(e.target).attr("href").substr(1);
    return false;
  });
});
