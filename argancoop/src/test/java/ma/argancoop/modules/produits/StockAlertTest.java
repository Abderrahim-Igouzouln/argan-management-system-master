package ma.argancoop.modules.produits;

import ma.argancoop.modules.produits.domain.services.StockAlert;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StockAlertTest {

    @Test
    void ajustementSousStockMinimum_creeNotification() {
        var result = StockAlert.checkAdjustment(10, 15, -3);
        assertTrue(result.valid());
        assertTrue(result.belowMinimum());
        assertEquals(7, result.newStock());
    }

    @Test
    void ajustementAUStockMinimum_neCreePasNotification() {
        var result = StockAlert.checkAdjustment(15, 15, 0);
        assertTrue(result.valid());
        assertFalse(result.belowMinimum());
        assertEquals(15, result.newStock());
    }

    @Test
    void ajustementAuDessusStockMinimum_neCreePasNotification() {
        var result = StockAlert.checkAdjustment(20, 15, -2);
        assertTrue(result.valid());
        assertFalse(result.belowMinimum());
        assertEquals(18, result.newStock());
    }

    @Test
    void ajustementNegatifRendantStockNegatif_echoue() {
        var result = StockAlert.checkAdjustment(5, 10, -10);
        assertFalse(result.valid());
        assertFalse(result.belowMinimum());
        assertEquals(-5, result.newStock());
    }

    @Test
    void ajustementNegatifDepuisZero_echoue() {
        var result = StockAlert.checkAdjustment(0, 5, -1);
        assertFalse(result.valid());
        assertFalse(result.belowMinimum());
        assertEquals(-1, result.newStock());
    }

    @Test
    void ajustementPositifAvecStockMinimum_estValide() {
        var result = StockAlert.checkAdjustment(5, 10, 10);
        assertTrue(result.valid());
        assertFalse(result.belowMinimum());
        assertEquals(15, result.newStock());
    }

    @Test
    void stockExactementMinimumApresAjustement_estValide() {
        var result = StockAlert.checkAdjustment(20, 10, -10);
        assertTrue(result.valid());
        assertFalse(result.belowMinimum());
        assertEquals(10, result.newStock());
    }
}
