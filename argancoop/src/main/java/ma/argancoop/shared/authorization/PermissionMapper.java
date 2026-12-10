package ma.argancoop.shared.authorization;

import ma.argancoop.shared.constants.Permissions;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class PermissionMapper {

    private static final Map<String, Set<String>> SIMPLE_TO_GRANULAR = new HashMap<>();

    static {
        SIMPLE_TO_GRANULAR.put("commandes", Set.of(
                Permissions.COMMANDE_VIEW,
                Permissions.COMMANDE_CREATE,
                Permissions.COMMANDE_UPDATE,
                Permissions.COMMANDE_CANCEL,
                Permissions.COMMANDE_CONFIRM
        ));
        SIMPLE_TO_GRANULAR.put("clients", Set.of(
                Permissions.CLIENT_VIEW,
                Permissions.CLIENT_CREATE,
                Permissions.CLIENT_UPDATE
        ));
        SIMPLE_TO_GRANULAR.put("produits", Set.of(
                Permissions.PRODUIT_VIEW,
                Permissions.PRODUIT_CREATE,
                Permissions.PRODUIT_UPDATE
        ));
        SIMPLE_TO_GRANULAR.put("stock", Set.of(
                Permissions.PRODUIT_STOCK_ADJUST
        ));
        SIMPLE_TO_GRANULAR.put("rapports", Set.of(
                Permissions.REPORT_VIEW,
                Permissions.REPORT_EXPORT_PDF,
                Permissions.REPORT_EXPORT_EXCEL
        ));
        SIMPLE_TO_GRANULAR.put("consultation", Set.of(
                Permissions.COMMANDE_VIEW,
                Permissions.CLIENT_VIEW,
                Permissions.PRODUIT_VIEW,
                Permissions.REPORT_VIEW
        ));
    }

    private PermissionMapper() {}

    public static Set<String> expand(Set<String> simplePermissions) {
        if (simplePermissions == null || simplePermissions.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> result = new HashSet<>();
        for (String sp : simplePermissions) {
            if ("*".equals(sp)) {
                result.add("*");
            } else {
                Set<String> mapped = SIMPLE_TO_GRANULAR.get(sp);
                if (mapped != null) {
                    result.addAll(mapped);
                } else {
                    result.add(sp);
                }
            }
        }
        return result;
    }
}
