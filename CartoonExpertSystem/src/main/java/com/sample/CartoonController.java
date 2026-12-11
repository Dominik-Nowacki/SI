
package com.sample;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.ClassObjectFilter;
import org.kie.api.definition.type.FactType;

public class CartoonController {

    private KieSession session;

    private FactType typPytania;
    private FactType typOdpowiedzi;
    private FactType typRekomendacji;

    public CartoonController() {

        KieServices ks = KieServices.Factory.get();

        KieContainer kc =
            ks.getKieClasspathContainer();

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


    // Pobieranie aktualnego pytania

    public String[] getCurrentQuestion() {

    	Collection<?> facts = session.getObjects(
		    new ClassObjectFilter(typPytania.getFactClass())
		);

        for (Object fact : facts) {

            String id = (String) typPytania.get(
                fact, "id"
            );

            String tekstId = (String) typPytania.get(
                fact, "tekstId"
            );

            return new String[] {id, tekstId};
        }

        return null;
    }


    // Przekazanie odpowiedzi do Drools

    public void answer(String questionId, boolean answer)
            throws Exception {

        Object fact = typOdpowiedzi.newInstance();

        typOdpowiedzi.set(
            fact, "pytanieId", questionId
        );

        typOdpowiedzi.set(
            fact, "tak", answer
        );

        session.insert(fact);

        session.fireAllRules();
    }


    // Pobieranie rekomendacji

    public List<String> getRecommendations() {

        List<String> result = new ArrayList<>();

        Collection<?> facts = session.getObjects(
    	    new ClassObjectFilter(
    	        typRekomendacji.getFactClass()
    	    )
    	);

        for (Object fact : facts) {

            String id = (String) typRekomendacji.get(
                fact, "kreskowkaId"
            );

            result.add(id);
        }

        return result;
    }


    // Zamkniêcie sesji

    public void close() {
        session.dispose();
    }
}
