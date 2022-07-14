package com.inttra.mercury.oceanschedules.client.external;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.client.external.cma.CmaClient;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.HamburgSudClient;
import com.inttra.mercury.oceanschedules.client.external.marfret.MarfretClient;
import com.inttra.mercury.oceanschedules.client.external.msc.MscClient;
import com.inttra.mercury.oceanschedules.client.external.one.OneClient;
import com.inttra.mercury.oceanschedules.client.external.spil.SpilClient;
import com.inttra.mercury.oceanschedules.client.external.wecclines.WeccClient;
import com.inttra.mercury.oceanschedules.exception.ProcessException;
import lombok.extern.slf4j.Slf4j;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ELASTICSEARCH_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.HS_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.MF_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SPIL_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WECC_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.MSC_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ONE_DEF_KEY;

@Slf4j
public class ExternalClientFactory {
    private final Injector injector;
    @Inject
    public ExternalClientFactory(Injector injector) {
        this.injector = injector;
    }

    public ExternalClient getExternalClient(String clientName) {
        switch (clientName) {
            case CMA_DEF_KEY:
                return injector.getInstance(CmaClient.class);
            case HS_DEF_KEY:
                return injector.getInstance(HamburgSudClient.class);
            case MF_DEF_KEY:
                return injector.getInstance(MarfretClient.class);
            case MSC_DEF_KEY:
                return injector.getInstance(MscClient.class);
            case ONE_DEF_KEY:
                return injector.getInstance(OneClient.class);
            case SPIL_DEF_KEY:
                return injector.getInstance(SpilClient.class);
            case WECC_DEF_KEY:
                return injector.getInstance(WeccClient.class);
            case ELASTICSEARCH_DEF_KEY:
                return null;
            default:
                throw new ProcessException(String.format("Unknown client %s", clientName));
        }
    }

}
