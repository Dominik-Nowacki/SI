package com.sample;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.kie.api.KieServices;
import org.kie.api.definition.type.FactType;
import org.kie.api.runtime.ClassObjectFilter;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

public class CartoonController {

    /** Pytanie przekazywane do GUI (niezalezne od klas generowanych przez Drools). */
    public static class Question {

        public static final String SINGLE = "single";
        public static final String MULTI = "multi";

        private final String id;
        private final String textId;
        private final String type;
        private final List<String> options;

        public Question(String id, String textId, String type,
                        List<String> options) {
            this.id = id;
            this.textId = textId;
            this.type = type;
            this.options = options;
        }

        public String getId() {
            return id;
        }

        public String getTextId() {
            return textId;
        }

        public List<String> getOptions() {
            return options;
        }

        public boolean isMultiple() {
            return MULTI.equals(type);
        }
    }

    private KieSession session;

    private FactType typPytania;
    private FactType typOdpowiedzi;
    private FactType typRekomendacji;

    public CartoonController() {

        KieServices ks = KieServices.Factory.get();

        KieContainer kc = ks.getKieClasspathContainer();

        session = kc.newKieSession("ksession-rules");

        typPytania = session.getKieBase().getFactType(
            "com.sample.rules", "Pytanie"
        );

        typOdpowiedzi = session.getKieBase().getFactType(
            "com.sample.rules", "Odpowiedz"
        );

        typRekomendacji = session.getKieBase().getFactType(
            "com.sample.rules", "Rekomendacja"
        );

        session.fireAllRules();
    }


    // Pobieranie aktualnego pytania (null, gdy nie ma wiecej pytan)

    @SuppressWarnings("unchecked")
    public Question getCurrentQuestion() {

        Collection<?> facts = session.getObjects(
            new ClassObjectFilter(typPytania.getFactClass())
        );

        for (Object fact : facts) {

            String id = (String) typPytania.get(fact, "id");
            String textId = (String) typPytania.get(fact, "tekstId");
            String type = (String) typPytania.get(fact, "typ");

            List<String> options = new ArrayList<>(
                (List<String>) typPytania.get(fact, "opcje")
            );

            return new Question(id, textId, type, options);
        }

        return null;
    }


    // Przekazanie odpowiedzi (jednej lub wielu opcji) do Drools

    public void answer(String questionId, List<String> selected)
            throws Exception {

        Object fact = typOdpowiedzi.newInstance();

        typOdpowiedzi.set(fact, "pytanieId", questionId);

        typOdpowiedzi.set(fact, "wybrane", new ArrayList<>(selected));

        session.insert(fact);

        session.fireAllRules();
    }


    // Pobieranie rekomendacji

    public List<String> getRecommendations() {

        List<String> result = new ArrayList<>();

        Collection<?> facts = session.getObjects(
            new ClassObjectFilter(typRekomendacji.getFactClass())
        );

        for (Object fact : facts) {

            String id = (String) typRekomendacji.get(fact, "kreskowkaId");

            result.add(id);
        }

        return result;
    }


    // Zamkniecie sesji

    public void close() {
        session.dispose();
    }
}
