package org.globalbioticinteractions.nomer.match;

import org.eol.globi.domain.NameType;
import org.eol.globi.domain.Taxon;
import org.eol.globi.domain.Term;
import org.eol.globi.domain.TermImpl;
import org.eol.globi.service.PropertyEnricherException;
import org.eol.globi.taxon.TermMatchListener;
import org.hamcrest.core.Is;
import org.junit.Test;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

import static junit.framework.TestCase.assertTrue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

public class ParserServiceGBIFTest extends ParserServiceTestAbstract {

    @Override
    protected ParserServiceAbstract getParserService() {
        return new ParserServiceGBIF();
    }


    @Test
    public void nameWithSubgenusAndAuthorship() throws PropertyEnricherException {

        AtomicBoolean foundMatch = new AtomicBoolean(false);
        getParserService().match(Arrays.asList(new TermImpl("someId", "Andrena (Aenandrena) aeneiventris Morawitz, 1872")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Andrena (Aenandrena) aeneiventris Morawitz, 1872"));
                assertThat(taxon.getName(), Is.is("Andrena aeneiventris"));
                assertThat(taxon.getAuthorship(), Is.is("Morawitz, 1872"));
                assertThat(taxon.getRank(), Is.is("species"));
                assertThat(taxon.getPath(), Is.is("Andrena | Aenandrena | aeneiventris"));
                assertThat(taxon.getPathNames(), Is.is("genus | infragenericEpithet | specificEpithet"));
                foundMatch.set(true);
            }
        });

        assertTrue(foundMatch.get());
    }

    @Test
    public void lowercaseGenusSp() throws PropertyEnricherException {
        AtomicBoolean foundMatch = new AtomicBoolean(false);
        getParserService().match(Arrays.asList(new TermImpl("", "vitis sp. (cult.)")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("vitis sp. (cult.)"));
                assertThat(taxon.getName(), Is.is("vitis sp. (cult.)"));
                assertThat(taxon.getAuthorship(), Is.is(nullValue()));
                assertThat(taxon.getRank(), Is.is(nullValue()));
                assertThat(taxon.getPath(), Is.is(nullValue()));
                assertThat(taxon.getPathNames(), Is.is(nullValue()));
                foundMatch.set(false);
            }
        });

        assertThat(foundMatch.get(), Is.is(false));
    }
    @Test
    public void uppercaseGenusSp() throws PropertyEnricherException {
        AtomicBoolean foundMatch = new AtomicBoolean(false);
        getParserService().match(Arrays.asList(new TermImpl("", "Vitis sp. (cult.)")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Vitis sp. (cult.)"));
                assertThat(taxon.getName(), Is.is("Vitis"));
                assertThat(taxon.getAuthorship(), Is.is(""));
                assertThat(taxon.getRank(), Is.is("species"));
                assertThat(taxon.getPath(), Is.is(nullValue()));
                assertThat(taxon.getPathNames(), Is.is(nullValue()));
                foundMatch.set(false);
            }
        });

        assertThat(foundMatch.get(), Is.is(false));
    }

    @Test
    public void nameWithVariantAndAuthorship() throws PropertyEnricherException {

        AtomicBoolean foundMatch = new AtomicBoolean(false);
        getParserService().match(Arrays.asList(new TermImpl("someId", "Andrena erberi var. sanguiniventris Friese, 1922")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Andrena erberi var. sanguiniventris Friese, 1922"));
                assertThat(taxon.getName(), Is.is("Andrena erberi var. sanguiniventris"));
                assertThat(taxon.getAuthorship(), Is.is("Friese, 1922"));
                assertThat(taxon.getRank(), Is.is("variety"));
                assertThat(taxon.getPath(), Is.is("Andrena | erberi | sanguiniventris"));
                assertThat(taxon.getPathNames(), Is.is("genus | specificEpithet | infraspecificEpithet"));
                foundMatch.set(true);
            }
        });

        assertTrue(foundMatch.get());
    }

    @Test
    public void nameWithSp() throws PropertyEnricherException {

        AtomicBoolean foundMatch = new AtomicBoolean(false);
        new ParserServiceGBIF(false).match(Arrays.asList(new TermImpl("someId", "Abia sp.")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Abia sp."));
                assertThat(taxon.getName(), Is.is("Abia sp."));
                assertThat(taxon.getAuthorship(), Is.is(""));
                assertThat(taxon.getRank(), Is.is("species"));
                assertThat(taxon.getPath(), Is.is("Abia"));
                assertThat(taxon.getPathNames(), Is.is("genus"));
                foundMatch.set(true);
            }
        });

        assertTrue(foundMatch.get());
    }

    @Test
    public void nameWithSpIgnoreAbbreviations() throws PropertyEnricherException {

        AtomicBoolean foundMatch = new AtomicBoolean(false);
        new ParserServiceGBIF(true).match(Arrays.asList(new TermImpl("someId", "Abia sp.")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Abia sp."));
                assertThat(taxon.getName(), Is.is("Abia"));
                assertThat(taxon.getAuthorship(), Is.is(""));
                assertThat(taxon.getRank(), Is.is("genus"));
                assertThat(taxon.getPath(), Is.is("Abia"));
                assertThat(taxon.getPathNames(), Is.is("genus"));
                foundMatch.set(true);
            }
        });

        assertTrue(foundMatch.get());
    }

    @Test
    public void nameWithSsp() throws PropertyEnricherException {

        AtomicBoolean foundMatch = new AtomicBoolean(false);
        new ParserServiceGBIF(false).match(Arrays.asList(new TermImpl("someId", "Abia ssp.")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Abia ssp."));
                assertThat(taxon.getName(), Is.is("Abia subsp."));
                assertThat(taxon.getAuthorship(), Is.is(""));
                assertThat(taxon.getRank(), Is.is("subspecies"));
                assertThat(taxon.getPath(), Is.is("Abia"));
                assertThat(taxon.getPathNames(), Is.is("genus"));
                foundMatch.set(true);
            }
        });

        assertTrue(foundMatch.get());
    }

    @Test
    public void nameWithCandidatus() throws PropertyEnricherException {

        AtomicBoolean foundMatch = new AtomicBoolean(false);
        getParserService().match(Arrays.asList(new TermImpl("someId", "Candidatus Endoriftia persephone")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Candidatus Endoriftia persephone"));
                assertThat(taxon.getName(), Is.is("Candidatus Endoriftia persephone"));
                assertThat(taxon.getRank(), Is.is("species"));
                assertThat(taxon.getPath(), Is.is("Endoriftia | persephone"));
                assertThat(taxon.getPathNames(), Is.is("genus | specificEpithet"));
                foundMatch.set(true);
            }
        });

        assertTrue(foundMatch.get());
    }

    @Test
    public void nameWithAggregate() throws PropertyEnricherException {

        AtomicBoolean foundMatch = new AtomicBoolean(false);
        getParserService().match(Arrays.asList(new TermImpl("someId", "Taraxacum agg.")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Taraxacum agg."));
                assertThat(taxon.getName(), Is.is("Taraxacum"));
                assertThat(taxon.getRank(), Is.is("genus"));
                assertThat(taxon.getPath(), Is.is("Taraxacum"));
                assertThat(taxon.getPathNames(), Is.is("genus"));
                foundMatch.set(true);
            }
        });

        assertTrue(foundMatch.get());
    }
    @Test
    public void nameWithSpeciesAggregate() throws PropertyEnricherException {

        AtomicBoolean foundMatch = new AtomicBoolean(false);
        getParserService().match(Arrays.asList(new TermImpl("someId", "Alchemilla vulgaris agg.")), new TermMatchListener() {
            @Override
            public void foundTaxonForTerm(Long aLong, Term term, NameType nameType, Taxon taxon) {
                assertThat(nameType, Is.is(NameType.SAME_AS));
                assertThat(term.getName(), Is.is("Alchemilla vulgaris agg."));
                assertThat(taxon.getName(), Is.is("Alchemilla vulgaris"));
                assertThat(taxon.getAuthorship(), Is.is(""));
                assertThat(taxon.getRank(), Is.is("species_aggregate"));
                assertThat(taxon.getPath(), Is.is("Alchemilla | vulgaris"));
                assertThat(taxon.getPathNames(), Is.is("genus | specificEpithet"));
                foundMatch.set(true);
            }
        });

        assertTrue(foundMatch.get());
    }



}