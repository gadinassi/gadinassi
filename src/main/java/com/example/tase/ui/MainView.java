package com.example.tase.ui;

import com.example.tase.model.DerivativeContract;
import com.example.tase.model.MarketSnapshot;
import com.example.tase.service.DerivativesService;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.RoundingMode;

@Route("")
@PageTitle("TASE Derivatives")
public class MainView extends VerticalLayout {

    private final DerivativesService derivativesService;
    private final Paragraph indexDetails;
    private final Grid<DerivativeContract> grid;

    public MainView(DerivativesService derivativesService) {
        this.derivativesService = derivativesService;

        setSizeFull();
        setPadding(true);

        H2 title = new H2("TASE Derivatives within ±100 points from index");
        indexDetails = new Paragraph("Click Refresh to load data from TASE API.");

        Button refreshButton = new Button("Refresh", event -> refresh());
        add(new HorizontalLayout(title, new Text(" "), refreshButton), indexDetails);

        grid = new Grid<>(DerivativeContract.class, false);
        grid.addColumn(DerivativeContract::symbol).setHeader("Symbol");
        grid.addColumn(DerivativeContract::contractName).setHeader("Contract");
        grid.addColumn(DerivativeContract::optionType).setHeader("Type");
        grid.addColumn(contract -> contract.strike().setScale(2, RoundingMode.HALF_UP)).setHeader("Strike");
        grid.addColumn(DerivativeContract::expirationDate).setHeader("Expiration");
        grid.setSizeFull();

        add(grid);
        expand(grid);

        refresh();
    }

    private void refresh() {
        try {
            MarketSnapshot snapshot = derivativesService.loadContractsNearIndex();
            indexDetails.setText("Index: " + snapshot.indexValue() + " | Showing strike range "
                    + snapshot.lowerBound() + " - " + snapshot.upperBound()
                    + " | Contracts: " + snapshot.derivatives().size());
            grid.setItems(snapshot.derivatives());
        } catch (Exception ex) {
            Notification.show("Failed to fetch TASE API data: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
        }
    }
}
