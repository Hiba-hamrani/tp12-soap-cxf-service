# TP 12 — Service SOAP avec Apache CXF (JAX-WS, JAXB, WSDL, WS-Security)

**Auteur :** Hibatalah Hamrani — 5ᵉ année DDSI, EMSI Marrakech
**Cours :** Architecture Microservices : Conception, Déploiement et Orchestration

Service SOAP construit en Java avec **Apache CXF** selon le chemin *code-first → WSDL → test → sécurité* :
le contrat Java (JAX-WS) génère le WSDL, les objets sont sérialisés en XML par **JAXB**, le service est
testé avec **SoapUI**, un **client Java** et des **tests JUnit**, puis protégé par **WS-Security (UsernameToken)**.

---

## 1. Architecture

```
 SoapUI / ClientDemo / SecureClientDemo
              │  requête SOAP (HTTP)
              ▼
 ┌────────────────────── Apache CXF (serveur Jetty embarqué, port 8080) ──────────────────────┐
 │  /services/hello          → JAX-WS → JAXB → HelloServiceImpl                               │
 │  /services/hello-secure   → WSS4JInInterceptor (UsernameToken) → JAX-WS → JAXB → Impl      │
 │  ?wsdl                    → WSDL généré automatiquement à partir de HelloService            │
 └─────────────────────────────────────────────────────────────────────────────────────────────┘
```

| Endpoint | URL | Sécurité |
|---|---|---|
| Public | `http://localhost:8080/services/hello` | aucune |
| Sécurisé | `http://localhost:8080/services/hello-secure` | UsernameToken `student` / `secret123` (PasswordText) |

Opérations : **SayHello**(name) → `greeting` (String) et **FindPerson**(id) → `person` (objet `Person`).

## 2. Structure du projet

```
soap-cxf-service
├── pom.xml
└── src
    ├── main/java/com/acme/cxf
    │   ├── model/Person.java                  # POJO JAXB (@XmlRootElement)
    │   ├── api/HelloService.java              # contrat JAX-WS (@WebService)
    │   ├── impl/HelloServiceImpl.java         # logique métier
    │   ├── security/UTPasswordCallback.java   # vérification UsernameToken (serveur)
    │   ├── security/ClientPasswordCallback.java # mot de passe du UsernameToken (client)
    │   ├── EndpointPublisher.java             # publication des endpoints CXF
    │   ├── Server.java                        # étape 5 : endpoint public
    │   ├── SecureServer.java                  # étape 10 : endpoints public + sécurisé
    │   └── client
    │       ├── ClientDemo.java                # étape 8 : client JAX-WS minimal
    │       ├── SecureClientFactory.java       # client CXF avec / sans UsernameToken
    │       └── SecureClientDemo.java          # étape 10 : démo bon token / sans token / mauvais mdp
    └── test/java/com/acme/cxf
        └── HelloServiceIntegrationTest.java   # 9 tests d'intégration JUnit 5
```

## 3. Technologies

Java 17 (compatible JDK 21/23) · Maven · Apache CXF 4.0.3 (Jakarta) · Jetty embarqué · JAXB 4 ·
WSS4J (cxf-rt-ws-security) · SLF4J simple · JUnit 5 · SoapUI.

## 4. Lancer le projet

1. Ouvrir le dossier dans IntelliJ IDEA (via `pom.xml`) et attendre le chargement Maven.
2. Build : `mvn -q -DskipTests package` (ou Maven → Lifecycle → package).
3. Lancer **`Server`** → ouvrir `http://localhost:8080/services/hello?wsdl`.
4. Lancer **`ClientDemo`** pendant que le serveur tourne.
5. Arrêter `Server`, lancer **`SecureServer`** (publie `/hello` et `/hello-secure`).
6. Lancer **`SecureClientDemo`**.
7. Tests : `mvn test` (les tests démarrent leur propre serveur sur le port **9091**).

> Port 8080 occupé ? Ajouter `-Dsoap.port=9090` dans *Run Configuration → VM options*.

## 5. Test avec SoapUI

**Projet public** : File → New SOAP Project → Initial WSDL `http://localhost:8080/services/hello?wsdl`,
cocher *Create sample requests for all operations*.

Requête `SayHello` :

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:api="http://api.cxf.acme.com/">
  <soapenv:Header/>
  <soapenv:Body>
    <api:SayHello>
      <name>Karim</name>
    </api:SayHello>
  </soapenv:Body>
</soapenv:Envelope>
```

Réponse attendue : `<greeting>Bonjour, Karim</greeting>`.

Requête `FindPerson` : même enveloppe avec `<api:FindPerson><id>P-777</id></api:FindPerson>` →
réponse `<person><age>36</age><id>P-777</id><name>Ada Lovelace</name></person>`.

> Le test de l'endpoint sécurisé dans SoapUI n'a pas été fait (partie passée en séance, sur consigne
> du professeur). La sécurité WS-Security reste vérifiée automatiquement par les tests JUnit (section 7).

## 6. Captures d'écran

### 6.1 Serveur CXF démarré (endpoints `/hello` et `/hello-secure`)

La console montre la création du service `{http://api.cxf.acme.com/}HelloService`, le démarrage de Jetty
sur le port 8080 et les deux URLs de WSDL publiées.

![Serveur CXF démarré](captures/1.png)

### 6.2 SoapUI — opération FindPerson

Requête envoyée avec `<id>P-777</id>` ; la réponse contient l'objet `person` sérialisé par JAXB
(`age` = 36, `id` = P-777, `name` = Ada Lovelace).

![SoapUI FindPerson](captures/2.png)

### 6.3 SoapUI — opération SayHello

Requête envoyée avec `<name>Karim</name>` ; réponse `<greeting>Bonjour, Karim</greeting>`.

![SoapUI SayHello](captures/3.png)

## 7. Tests d'intégration (JUnit 5)

`HelloServiceIntegrationTest` démarre les deux endpoints sur le port 9091 puis vérifie :

1. le WSDL est accessible et contient `SayHello`, `FindPerson`, `HelloServicePort` ;
2. `SayHello("Hibatalah")` → `Bonjour, Hibatalah` ;
3. `SayHello("")` → `Bonjour, inconnu` ;
4. `FindPerson("P-777")` → objet `Person` complet (JAXB) ;
5. le client JAX-WS standard (`Service.create` + `QName`) fonctionne ;
6. endpoint sécurisé : succès avec `student/secret123` ;
7. endpoint sécurisé : refus sans token ;
8. endpoint sécurisé : refus avec un mauvais mot de passe ;
9. endpoint sécurisé : refus avec un utilisateur inconnu.

## 8. Corrections et améliorations par rapport à l'énoncé

| Point de l'énoncé | Problème | Correction |
|---|---|---|
| `Server` et `SecureServer` tous deux sur le port 8080 | Lancés en même temps, le 2ᵉ échoue (*Address already in use*) | `SecureServer` publie **les deux** endpoints ; on arrête `Server` avant de le lancer |
| Code de publication dupliqué | Même configuration CXF écrite deux fois | Classe `EndpointPublisher` réutilisée par les serveurs et les tests |
| Conseil `jaxb.runtime.version` = 4.0.2 alors que les propriétés indiquent 4.0.3 | Incohérence | Une seule propriété (4.0.3), utilisée dans `<dependencyManagement>` |
| `<maven.compiler.source/target>` + `<release>` | Doublon | Seulement `release 17` |
| `new URL(String)` dans `ClientDemo` | Déprécié depuis Java 20 | `URI.create(...).toURL()` |
| Pas de binding SLF4J | Avertissement `No SLF4J providers` au démarrage de Jetty | Ajout de `slf4j-simple` |
| Logs CXF à activer manuellement (étape 11) | Difficile de voir les messages SOAP | `LoggingFeature` (pretty) : chaque requête/réponse SOAP s'affiche dans la console |
| `wss4j-ws-security-common` cité à l'étape 1 | Déjà apporté par `cxf-rt-ws-security` | Dépendance unique `cxf-rt-ws-security` |
| `sayHello` : seul `null` donne « inconnu » | Un nom vide donnait `Bonjour, ` | `null` **ou vide** → `Bonjour, inconnu` |
| Aucun client Java pour l'endpoint sécurisé | Test de la sécurité uniquement via SoapUI | `SecureClientDemo` + `SecureClientFactory` (WSS4JOutInterceptor) |
| Défi « test d'intégration automatisé » | Optionnel | Fait : 9 tests JUnit 5 |

> Remarque : en *PasswordText*, le mot de passe circule en clair dans le message (visible dans les logs).
> En production : **PasswordDigest + HTTPS**, signature et chiffrement (voir défi).

## 9. Checklist de validation

- [x] WSDL accessible et parsable
- [x] `SayHello` et `FindPerson` fonctionnels (SoapUI + client Java)
- [x] `Person` correctement sérialisé (JAXB)
- [x] Endpoint sécurisé : refus sans token, succès avec `student/secret123` (vérifié par les tests JUnit)
- [x] Code organisé (packages `api`, `impl`, `model`, `security`, `client`)
- [x] Défi : test d'intégration automatisé de l'endpoint sécurisé