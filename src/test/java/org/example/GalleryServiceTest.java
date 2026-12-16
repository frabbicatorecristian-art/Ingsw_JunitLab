package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GalleryServiceTest {

    private GalleryService galleryService;

    // @BeforeEach crea uno stato nuovo per ogni test, indipendente dall'ordine di esecuzione.
    @BeforeEach
    void setUp() {
        galleryService = new GalleryService();
        galleryService.register("alice", "password123");
    }

    @Test
    void testRemoveExistingImage() {
        GalleryImage image = galleryService.addImage("alice", "Sunset", "/sunset.jpg",Set.of("nature"));
        boolean result = galleryService.removeImage("alice", image.getId());

        assertTrue(result);
        assertTrue(galleryService.getImages("alice").isEmpty());
    }

    @Test
    void testRemoveNonExistingImage() {
        GalleryImage image = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        UUID nonExistingId = UUID.randomUUID();

        boolean result = galleryService.removeImage(
                "alice", nonExistingId);

        assertFalse(result);

        // Un tentativo fallito non deve modificare le immagini già presenti.
        assertEquals(1, galleryService.getImages("alice").size());
        assertEquals(image.getId(),
                galleryService.getImages("alice").get(0).getId());
    }

    @Test
    void testRemoveImageFromEmptyGallery() {
        boolean result = galleryService.removeImage(
                "alice", UUID.randomUUID());

        assertFalse(result);
        assertTrue(galleryService.getImages("alice").isEmpty());
    }

    @Test
    void testRemoveImageTwice() {
        GalleryImage image = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        boolean firstRemoval = galleryService.removeImage(
                "alice", image.getId());

        boolean secondRemoval = galleryService.removeImage(
                "alice", image.getId());

        assertTrue(firstRemoval);

        // La seconda rimozione restituisce false perché l'immagine è già stata eliminata.
        assertFalse(secondRemoval);
        assertTrue(galleryService.getImages("alice").isEmpty());
    }

    @Test
    void testRemoveOnlySelectedImage() {
        GalleryImage image1 = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        GalleryImage image2 = galleryService.addImage(
                "alice", "Mountain", "/mountain.jpg",
                Set.of("travel"));

        boolean result = galleryService.removeImage(
                "alice", image1.getId());

        List<GalleryImage> images =
                galleryService.getImages("alice");

        assertTrue(result);
        assertEquals(1, images.size());
        assertEquals(image2.getId(), images.get(0).getId());
    }

    @Test
    void testRemoveImageFromMiddle() {
        GalleryImage image1 = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        GalleryImage image2 = galleryService.addImage(
                "alice", "Mountain", "/mountain.jpg",
                Set.of("travel"));

        GalleryImage image3 = galleryService.addImage(
                "alice", "Ocean", "/ocean.jpg",
                Set.of("water"));

        boolean result = galleryService.removeImage(
                "alice", image2.getId());

        List<GalleryImage> images =
                galleryService.getImages("alice");

        // Verifichiamo anche che le immagini rimaste conservino il loro ordine.
        assertTrue(result);
        assertEquals(2, images.size());
        assertEquals(image1.getId(), images.get(0).getId());
        assertEquals(image3.getId(), images.get(1).getId());
    }

    @Test
    void testRemoveImageFromDifferentAccount() {
        galleryService.register("bob", "password456");

        GalleryImage image = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        boolean result = galleryService.removeImage(
                "bob", image.getId());

        // Un'operazione sulla galleria di Bob non deve cambiare quella di Alice.
        assertFalse(result);
        assertEquals(1, galleryService.getImages("alice").size());
        assertTrue(galleryService.getImages("bob").isEmpty());
    }

    @Test
    void testRemoveImageWithNullId() {
        // Verifica il messaggio esatto quando il testo dell'errore fa parte del comportamento atteso.
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> galleryService.removeImage("alice", null));
        assertEquals("Image id cannot be null", exception.getMessage());
    }

    @Test
    void testRemoveImageWithNullUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> galleryService.removeImage(null, UUID.randomUUID()));
    }

    @Test
    void testRemoveImageWithBlankUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> galleryService.removeImage("   ", UUID.randomUUID()));
    }

    @Test
    void testRemoveImageWithUnknownUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> galleryService.removeImage("unknown", UUID.randomUUID()));
    }

    // AGGIUNTA DI IMMAGINI

    @Test
    void testAddImageSuccessfully() {
        GalleryImage image = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        assertNotNull(image);
        assertEquals(1, galleryService.getImages("alice").size());
        // assertSame verifica che il risultato sia proprio l'oggetto conservato nella galleria.
        assertSame(image, galleryService.getImages("alice").get(0));
    }

    @Test
    void testAddImageWithCorrectDetails() {
        GalleryImage image = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature", "travel"));

        assertEquals("Sunset", image.getTitle());
        assertEquals("/sunset.jpg", image.getImagePath());
        assertEquals(Set.of("nature", "travel"), image.getTags());
        assertNotNull(image.getId());
    }

    @Test
    void testAddMultipleImages() {
        GalleryImage image1 = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        GalleryImage image2 = galleryService.addImage(
                "alice", "Mountain", "/mountain.jpg",
                Set.of("travel"));

        List<GalleryImage> images =
                galleryService.getImages("alice");

        // Gli ID verificano quali immagini sono presenti e in quale ordine.
        assertEquals(2, images.size());
        assertEquals(image1.getId(), images.get(0).getId());
        assertEquals(image2.getId(), images.get(1).getId());
    }

    @Test
    void testAddImageToDifferentAccounts() {
        galleryService.register("bob", "password456");

        GalleryImage image1 = galleryService.addImage(
                "alice", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        GalleryImage image2 = galleryService.addImage(
                "bob", "Mountain", "/mountain.jpg",
                Set.of("travel"));

        assertEquals(1, galleryService.getImages("alice").size());
        assertEquals(1, galleryService.getImages("bob").size());

        assertEquals(image1.getId(), galleryService.getImages("alice").get(0).getId());
        assertEquals(image2.getId(), galleryService.getImages("bob").get(0).getId());
    }

    @Test
    void testAddImageWithCaseInsensitiveUsername() {
        GalleryImage image = galleryService.addImage(
                "ALICE", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        assertNotNull(image);
        assertEquals(1, galleryService.getImages("alice").size());
    }

    @Test
    void testAddImageWithSpacesInUsername() {
        GalleryImage image = galleryService.addImage(
                "  alice  ", "Sunset", "/sunset.jpg",
                Set.of("nature"));

        assertNotNull(image);
        assertEquals(1, galleryService.getImages("alice").size());
    }

    @Test
    void testAddImageWithNullUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> galleryService.addImage(
                        null, "Sunset", "/sunset.jpg", Set.of("nature")));
        // Dopo l'eccezione, verifichiamo che non sia stata aggiunta alcuna immagine.
        assertTrue(galleryService.getImages("alice").isEmpty());
    }

    @Test
    void testAddImageWithBlankUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> galleryService.addImage(
                        "   ", "Sunset", "/sunset.jpg", Set.of("nature")));
        assertTrue(galleryService.getImages("alice").isEmpty());
    }

    @Test
    void testAddImageWithUnknownUsername() {
        // Verifica il messaggio esatto quando il testo dell'errore fa parte del comportamento atteso.
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> galleryService.addImage(
                        "unknown", "Sunset", "/sunset.jpg", Set.of("nature")));
        assertEquals("No gallery exists for that username", exception.getMessage());
        assertTrue(galleryService.getImages("alice").isEmpty());
    }

    //Provo con una registrazione duplicata
    @Test
    void RegistrazioneDuplicata(){
        IllegalStateException exception= assertThrows(IllegalStateException.class, () -> galleryService.register("alice", "password123"));
        assertEquals("That username is already registered", exception.getMessage());
    }

    //test che fallisce, testo diverso dal messaggio atteso
    @Test
    void RisultatoAttesoDiversoRegistrazione(){
        IllegalStateException exception= assertThrows(IllegalStateException.class, () -> galleryService.register("alice", "password123"));
        assertEquals("That username is already registeredo", exception.getMessage());
    }

    //Provo con una registrazione per testare il case-sensitive
    @Test
    void RegistrazioneMaiuscoloMinuscolo(){
        IllegalStateException exception= assertThrows(IllegalStateException.class, ()-> galleryService.register("AlIcE", "password123"));
        assertEquals("That username is already registered", exception.getMessage());
    }

    //Registro Bob con la stessa password di alice e vedo se riesco ad accedere con la stessa password
    @Test
    void DueUtentiStessaPassword(){
        galleryService.register("Bob", "password123");
        assertTrue(galleryService.login("Bob", "password123"));
        assertTrue(galleryService.login("Alice", "password123"));
    }

    //Login con account nullo
    //1. Username nullo
    @Test
    void LoginUsernameNullo(){
        assertFalse(galleryService.login(null, "password123"));
    }

    //2. Password nulla
    @Test
    void LoginPasswordNullo(){
        assertFalse(galleryService.login("Alice", null));
    }

    //Cerco di fare il login su un account inesistente
    @Test
    void LoginAccountInesistente(){
        assertFalse(galleryService.login("Marco", "Patata123"));
    }

    //faccio il login per testare gli spazi
    @Test
    void LoginConSpazi(){
        assertTrue(galleryService.login("   Alice   ", "password123"));
    }

    //faccio il login per testate il case-sensitive
    @Test
    void LoginCaseSensitive(){
        assertTrue(galleryService.login("ALICE", "password123"));
    }

    //Registrazione con nome stringa vuota
    @Test
    void RegistrazioneStringaVuotaNome(){
        IllegalArgumentException exception= assertThrows(IllegalArgumentException.class, ()->galleryService.register("", "Suca"));
        assertEquals("Username must contain at least 3 characters", exception.getMessage());
    }

    //Mi registro con passoword vuota
    @Test
    void RegistrazioneStringaVuotaPassword(){
        IllegalArgumentException exception= assertThrows(IllegalArgumentException.class, ()->galleryService.register("CRI", ""));
        assertEquals("Password must contain at least 6 characters", exception.getMessage());
    }

    //Mi registro con una password di 6 carattere, il minimo
    @Test
    void valorePasswordAlLimite(){
        galleryService.register("bob", "123456");
        assertTrue(galleryService.login("Bob", "123456"));
    }

    //Mi registro con una password sotto il limite di 1
    @Test
    void valorePasswordsottoLimite(){
        IllegalArgumentException io= assertThrows(IllegalArgumentException.class, () -> galleryService.register("bob", "12345"));
        assertFalse(galleryService.login("  Bob  ", "12345"));
        assertEquals("Password must contain at least 6 characters", io.getMessage());
    }

    //Mi registro con un un username di 2 caratteri, 1 sotto il limite
    @Test
    void UsernameSottoIlLimite(){
        IllegalArgumentException io= assertThrows(IllegalArgumentException.class, ()-> galleryService.register("UB", "1234")); //qui ho messo una password volutamente sotto il limite, perchè essa dovrebbe generare un eccezione, ma prima ancora di venir eseguita viene catturata l'eccezione del'username che è sotto il limite, quindi non viene eseguita la validazione della password
        assertEquals("Username must contain at least 3 characters", io.getMessage());
    }

    //Provo a fare il login con password sbagliate
    @Test
    void LoginPasswordSbagliata(){
        assertFalse(galleryService.login("alice", "Password123"));
    }


    //TEST SULLE IMMAGINI
    //test su galleria vuota
    @Test
    void immaginiSuListaVuota(){
        assertEquals(0, galleryService.getImages("Alice").size());
    }

    //test su galleria, provo ad inserire un immagine, galleria non modificabile
    @Test
    void galleriaNonModificabile(){
        GalleryImage nuova= new GalleryImage("Nudino", "/nudino.jpg", Set.of("naked"));
        galleryService.addImage("alice", "Nudino", "/nudino.jpg", Set.of("naked"));
        assertThrows(UnsupportedOperationException.class, ()-> galleryService.getImages("alice").add(nuova));
        assertEquals(1, galleryService.getImages("alice").size());
    }

    //Test per verificare che la lista contenga effettivamente tutte le immagini dell'utente

    @Test
    void listaContieneTutteLeImmagini(){
        GalleryImage immagine=galleryService.addImage("alice", "Piedi", "/piedi.jpg", Set.of("feet"));
        GalleryImage immagine2=galleryService.addImage("alice", "Nudino", "/nudino.jpg", Set.of("naked"));
        assertEquals(2, galleryService.getImages("alice").size());
        assertTrue(galleryService.getImages("alice").contains(immagine));
        assertTrue(galleryService.getImages("alice").contains(immagine2));
    }

    //verifico coas restituisce ad un account non registrato
    @Test
    void listaImmaginiAccountInesistente(){
        IllegalArgumentException io= assertThrows(IllegalArgumentException.class, ()-> galleryService.getImages("Luca"));
        assertEquals("No gallery exists for that username", io.getMessage());
    }

    //test per account null o vuoto
    @Test
    void listaImmaginiAccountNulloOVuoto() {
        IllegalArgumentException io = assertThrows(IllegalArgumentException.class, () -> galleryService.getImages(null));
        assertEquals("Username cannot be blank", io.getMessage());
        IllegalArgumentException io2 = assertThrows(IllegalArgumentException.class, () -> galleryService.getImages("   "));
        assertEquals("Username cannot be blank", io2.getMessage());
    }

    //test per verificare che le due eventuali liste di due utenti siano divers
    @Test
    void listeDiverseUtentiDiversi(){
        galleryService.register("Bob", "password123");
        GalleryImage g1= galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        GalleryImage g2= galleryService.addImage("Bob", "cane", "/cane.jpg", Set.of("animali"));
        assertFalse(galleryService.getImages("alice").contains(g2));
        assertFalse(galleryService.getImages("bob").contains(g1));
        assertTrue(galleryService.getImages("alice").contains(g1));
        assertTrue(galleryService.getImages("bob").contains(g2));
    }

    //FINDBYTAG
    //test tag nullo o vuoto
    @Test
    void tagNulloOVuoto(){
        IllegalArgumentException io= assertThrows(IllegalArgumentException.class, ()-> galleryService.findByTag("alice", null));
        assertEquals("Tag cannot be blank", io.getMessage());
        IllegalArgumentException io2= assertThrows(IllegalArgumentException.class, ()-> galleryService.findByTag("alice", "   "));
        assertEquals("Tag cannot be blank", io2.getMessage());
    }

    //tag su un account inesistente
    @Test
    void tagAccountInesistente(){
        IllegalArgumentException io= assertThrows(IllegalArgumentException.class, ()->galleryService.findByTag("Luca", "animali"));
        assertEquals("No gallery exists for that username", io.getMessage());
        assertFalse(galleryService.login("Luca", "password123"));
    }

    //testo il case sensitive del tag
    @Test
    void tagCaseSensitive() {
        GalleryImage prova = galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        List<GalleryImage> g2= galleryService.findByTag("alice", "ANIMALI");
        assertTrue(g2.contains(prova));
    }

    //Test per verificare che il tag sia memorizzato in minuscolo
    @Test
    void memorizzatoCorrettamenteMinuscolo(){
        GalleryImage p= galleryService.addImage("alice", "dog", "/dog.jpg", Set.of("ANIMALI"));
        assertEquals(Set.of("animali"), p.getTags());
    }

    //test per gli spazi, trim
    @Test
    void verficaTrimTag(){
        GalleryImage gg= galleryService.addImage("alice", "goku", "/wallper/goku.jpg", Set.of("wallpers"));
        List<GalleryImage> gg2= galleryService.findByTag("alice", "   WALLPERS  ");
        assertEquals(List.of(gg), gg2);
        assertTrue(gg2.contains(gg));
    }

    //test due immagini con tag diversi, verifico che me ne restituisce effettivamente solo quella cercata
    @Test
    void dueImmaginiTagDiversi(){
        GalleryImage g1=galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        GalleryImage g2= galleryService.addImage("alice", "cane", "/cane.jpg", Set.of("animali2"));
        assertEquals(2, galleryService.getImages("alice").size()); //la galleria deve comunque contenere due immagini
        List<GalleryImage> g=galleryService.findByTag("alice", "animali2");
        assertTrue(g.contains(g2));
        assertFalse(g.contains(g1));
        assertEquals(1, g.size());
    }

    //test due immagini con tag uguali ma case-insensitive, verifico che mi restituisce tutte e due
    @Test
    void dueImmaginiTagUgualiCaseInsensitive(){
        GalleryImage g1=galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        GalleryImage g2= galleryService.addImage("alice", "cane", "/cane.jpg", Set.of("ANIMALI"));
        assertNotEquals(g1, g2); //le due immagini devono comunque essere diverse
        List<GalleryImage> g= galleryService.findByTag("alice", "animali");
        assertEquals(List.of(g1, g2), g); //mi dovrebbe restituire tutte e due perchè il tag diventa uguale dopo il trim ed il lowercase
        assertTrue(g.contains(g1));
        assertTrue(g.contains(g2));
    }

    //test case sensitive
    @Test
    void salvataMaiuscoloNonTrovataMinuscolo(){
        GalleryImage g1=galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("ANIMALI"));
        List<GalleryImage> g= galleryService.findByTag("alice", "animali");
        assertTrue(g.contains(g1));
    }

    //test, stessa immagine alice e bob
    @Test
    void stessaImmagineAccoutnDivers(){
        galleryService.register("bob", "password123");
        GalleryImage a1=galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali", "furry"));
        GalleryImage a2=galleryService.addImage("bob", "gatto", "/gatto.jpg", Set.of("animali", "furry"));
        List<GalleryImage> g1= galleryService.findByTag("alice", "furry");
        List<GalleryImage> g2= galleryService.findByTag("Bob", "furry");
        assertEquals(List.of(a1), g1);
        assertEquals(List.of(a2), g2);
        assertNotEquals(a1, a2);
    }


    //test per verificare che modfica un'immagine
    @Test
    void modificaImmagine(){
        GalleryImage g1=galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        UUID ID= g1.getId();
        Boolean io= galleryService.editImage("alice",ID, "gattoNuovo", Set.of("animali2"));
        assertTrue(io);
    }
    //TEST editImage
    @Test
    void testImageIDNull(){
        IllegalArgumentException io= assertThrows(IllegalArgumentException.class, ()-> galleryService.editImage("alice", null, "Nuovo", Set.of("Novita")));
        assertEquals("Image id cannot be null", io.getMessage());

    }
    //Verifica che il vecchio tag non esista più
    @Test
    void vecchioTagSostituito(){
        GalleryImage g1=galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        UUID ID= g1.getId();
        Boolean io= galleryService.editImage("alice",ID, "gattoNuovo", Set.of("animali2"));
        assertTrue(io);
        List<GalleryImage> g2= galleryService.findByTag("Alice", "animali");
        List<GalleryImage> g3= galleryService.findByTag("Alice", "animali2");
        assertEquals(List.of(g1), g3);
        assertFalse(g2.contains(g1));
    }

    //test ID inesistente
    @Test
    void testIDInesistente(){
        UUID id = UUID.randomUUID();
        Boolean b= galleryService.editImage("alice", id, "mela", Set.of("frutta"));
        assertFalse(b);
    }

    //Non modifica l'immagine di altro account
    @Test
    void modificaQuellaGiusta(){
        GalleryImage g1= galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        GalleryImage g2= galleryService.addImage("bob", "gatto", "/gatto.jpg", Set.of("animali"));

    }

    //test tag nullo, vuoto
    @Test
    void tagNulloOVuotoEdit(){
        GalleryImage g1= galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        NullPointerException g2= assertThrows(NullPointerException.class, ()->galleryService.editImage("alice", g1.getId(), "gattoNuovo", null));
        assertEquals("Tags cannot be blank", g2.getMessage());
    }

    //titolo nullo, modifica non valida
    @Test
    void titoloNulloNienteModifica(){
        GalleryImage g1= galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        IllegalArgumentException g2= assertThrows(IllegalArgumentException.class, ()->galleryService.editImage("alice", g1.getId(), "", Set.of("animali2")));
        assertEquals("Title cannot be blank", g2.getMessage());
        assertEquals("gatto", g1.getTitle());
        assertNotEquals(Set.of("animali2"), g1.getTags());
    }

    //test per verificare che un altro utente non modifichi la foto di un altro
    @Test
    void modificaSoloIlSuo(){
        GalleryImage g1= galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        galleryService.register("bob", "password123");
        GalleryImage g2= galleryService.addImage("bob", "cane", "/cane.jpg", Set.of("animali"));
        Boolean b1= galleryService.editImage("Bob", g2.getId(), "gattoNuovo", Set.of("animali3"));
        assertTrue(b1); //bob ha modificato la sua
        assertEquals("gattoNuovo", g2.getTitle());
        assertEquals("gatto", g1.getTitle());
    }

    // il codice aggiorna anche le immagini di altri utenti con lo stesso percorso
    @Test
    void editImageUpdatesAllImagesWithSamePath() {
        galleryService.register("bob", "password123");
        GalleryImage g1 = galleryService.addImage("alice", "gatto", "/gatto.jpg", Set.of("animali"));
        GalleryImage g2 = galleryService.addImage("bob", "cane", "/gatto.jpg", Set.of("animali"));
        boolean risultato = galleryService.editImage("alice", g1.getId(), "gatto nuovo", Set.of("nuovo"));
        assertTrue(risultato);
        assertEquals("gatto nuovo", g1.getTitle());
        assertEquals("gatto nuovo", g2.getTitle());   // anche Bob è cambiato
        assertEquals(Set.of("nuovo"), g2.getTags());
    }

    //SETFAVOURITE
    //immagine id non può essere nulla

    @Test
    void idNonNullo(){
        IllegalArgumentException io= assertThrows(IllegalArgumentException.class, ()-> galleryService.setFavorite("alice", null, false));
        assertEquals("Image id cannot be null", io.getMessage());
    }

    //galleria vuota, nessun favorito
    @Test
    void galleriaVuota(){
        UUID id= UUID.randomUUID();
        Boolean b= galleryService.setFavorite("alice", id, false);
        assertFalse(b);
        assertEquals(0, galleryService.getImages("alice").size());
    }

    //modifica effettivamente il valore
    @Test
    void modificaImmagineFavorito() {
        GalleryImage g2 = galleryService.addImage("alice", "cane", "/gatto.jpg", Set.of("animali"));
        assertFalse(g2.isFavorite());
        boolean risultato = galleryService.setFavorite("alice", g2.getId(), true);
        assertTrue(risultato);
        assertFalse(g2.isFavorite());
    }

    //modifico l'immagine di alice e bob resta uguale
    @Test
    void favoriteAliceNotBob(){
        galleryService.register("bob", "password123");
        GalleryImage g1 = galleryService.addImage("alice", "cane", "/cane.jpg", Set.of("animali"));
        GalleryImage g2 = galleryService.addImage("bob", "cane", "/cane.jpg", Set.of("animali"));
        assertFalse(g1.isFavorite());
        assertFalse(g2.isFavorite());
        boolean risultato = galleryService.setFavorite("bob", g2.getId(), true);
        assertTrue(risultato);
        assertTrue(g2.isFavorite());
        assertFalse(g1.isFavorite());
    }

    //SEARCHIMAGE
    //sorted null
    @Test
    void testSortedNull(){
        IllegalArgumentException io= assertThrows(IllegalArgumentException.class, ()-> galleryService.searchImages("alice", "goku", "anime", true, null));
        assertEquals("Sort order cannot be null", io.getMessage());
    }

    //test di verifica effettiva
    @Test
    void funzionamentoEffettivoTest(){
        GalleryImage g1= galleryService.addImage("alice", "Goku", "/eroe.jpg", Set.of("anime"));
        GalleryImage g2= galleryService.addImage("alice", "GOKU bambino", "/eroe.jpg", Set.of("dragon ball", "combattimenti"));
        GalleryImage g3 = galleryService.addImage("alice", "Naruto", "/naruto.jpg", Set.of("anime"));
        galleryService.setFavorite("alice", g1.getId(), true);
        galleryService.setFavorite("alice", g2.getId(), true);
        galleryService.setFavorite("alice", g3.getId(), true);
        List<GalleryImage> l1= galleryService.searchImages("alice", "goku", "anime", true, ImageSortOrder.TITLE_DESCENDING);
        assertTrue(l1.contains(g1));
        assertEquals(List.of(g1), l1);
        assertFalse(l1.contains(g3));
        assertFalse(l1.contains(g2));
        assertEquals(1, l1.size());
    }

    //test, solo le favorite
    @Test
    void soloFavorite(){
        GalleryImage g1= galleryService.addImage("alice", "Goku", "/eroe.jpg", Set.of("anime"));
        GalleryImage g2= galleryService.addImage("alice", "GOKU bambino", "/eroe.jpg", Set.of("anime", "combattimenti"));
        galleryService.setFavorite("alice", g1.getId(), true);
        galleryService.setFavorite("alice", g2.getId(), false);
        List<GalleryImage> l1= galleryService.searchImages("alice", "goku", "anime", true, ImageSortOrder.TITLE_DESCENDING);
        assertFalse(l1.contains(g2));
        assertEquals(List.of(g1), l1);
    }

    //test che verifica se ordina correttamente
    @Test
    void ordineCorretto(){
        GalleryImage g1= galleryService.addImage("alice", "Goku", "/eroe.jpg", Set.of("anime"));
        GalleryImage g2= galleryService.addImage("alice", "vegeta", "/eroe.jpg", Set.of("dragon ball", "combattimenti"));
        GalleryImage g3 = galleryService.addImage("alice", "Naruto", "/naruto.jpg", Set.of("anime"));
        galleryService.setFavorite("alice", g1.getId(), false);
        galleryService.setFavorite("alice", g2.getId(), false);
        galleryService.setFavorite("alice", g3.getId(), false);
        List<GalleryImage> l1= galleryService.searchImages("alice", null, null, false, ImageSortOrder.TITLE_DESCENDING);
        assertEquals(List.of(g2, g3, g1), l1);
    }

    //ricerca case sensitive
    @Test
    void ricercaCaseSensitive(){
        GalleryImage g1= galleryService.addImage("alice", "GOKU", "/eroe.jpg", Set.of("ANIME"));
        galleryService.setFavorite("alice", g1.getId(), true);
        List<GalleryImage> l1= galleryService.searchImages("alice", "goku", "anime", true, ImageSortOrder.TITLE_DESCENDING);
        assertEquals(List.of(g1), l1);
    }

    //cerca nel profilo giusto
    @Test
    void cercaNelProfiloGiysto(){
        galleryService.register("BOB", "password123");
        GalleryImage g1= galleryService.addImage("alice", "GOKU", "/eroe.jpg", Set.of("ANIME"));
        GalleryImage g2= galleryService.addImage("bob", "GOKU", "/eroe.jpg", Set.of("ANIME"));
        galleryService.setFavorite("alice", g1.getId(), true);
        galleryService.setFavorite("bob", g2.getId(), true);
        List<GalleryImage> l1= galleryService.searchImages("alice", "goku", "anime", true, ImageSortOrder.TITLE_DESCENDING);
        assertFalse(l1.contains(g2));
        assertEquals(List.of(g1), l1);
    }

    //Test duplicati
    @Test
    void immaginiDuplicate(){
            GalleryImage g1= galleryService.addImage("alice", "GOKU", "/eroe.jpg", Set.of("ANIME"));
            GalleryImage g2= galleryService.addImage("alice", "GOKU", "/eroe.jpg", Set.of("ANIME"));
            galleryService.setFavorite("alice", g1.getId(), true);
            galleryService.setFavorite("alice", g2.getId(), true);
            List<GalleryImage> l1= galleryService.searchImages("alice", "goku", "anime", true, ImageSortOrder.TITLE_DESCENDING);
            assertEquals(List.of(g1, g2), l1);
    }
}
