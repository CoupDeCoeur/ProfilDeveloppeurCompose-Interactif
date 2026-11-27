# 1. Profil développeur interactif BERRY Romain

## 2. Description de l'application
Application Android en Jetpack Compose qui présente mon profil de développeur Android junior sous la forme d'un petit portfolio interactif.
En plus du profil (en-tête, présentation, compétences, contact), l'utilisateur peut maintenant :
- 'rechercher un projet' par son titre, une technologie (ex. « Kotlin », « Git ») ou un mot de sa description ;
- 'ajouter ou retirer un projet des favoris' avec l'icône coeur ;
- 'afficher uniquement les projets favoris' grâce au filtre « Favoris uniquement » ;
- 'voir le nombre de projets affichés' (« 1 projet affiché », « 3 projets affichés »), qui change avec la recherche et le filtre ;
- 'afficher ou masquer les informations de contact'.

Les données restent locales ("data/ProfileData.kt") : pas d'API, pas de base de données, pas de navigation.

## 3. États gérés par l'application
L'état principal de l'écran est regroupé dans "ProfileUiState" et géré par "ProfileViewModel" :
- "profile" : les données du profil (nom, rôle, compétences, projets, contact) ;
- "searchQuery" : le texte de recherche ;
- "showOnlyFavorites" : le filtre « favoris uniquement » (activé ou non) ;
- "favoriteProjectIds" : les identifiants des projets favoris ;
- "visibleProjects" : la liste des projets réellement affichée, recalculée après chaque action.

Le nombre de projets affichés n'est pas stocké : il est déduit de "visibleProjects.size".

## 4. État local
'Quel état avez-vous conservé directement dans un composable et pourquoi ?'

J'ai conservé "isExpanded" dans le composable "ContactSection". Il indique si les informations de contact (email, localisation, disponibilité) sont affichées ou masquées.
Cet état concerne uniquement l'affichage de ce bloc : aucune autre partie de l'écran n'en a besoin et il n'a aucun lien avec les projets. Le placer dans le ViewModel n'apporterait rien.
J'utilise "rememberSaveable" plutôt que "remember" pour que le bloc reste ouvert après une rotation de l'écran.

## 5. State Hoisting
'Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?'

"ProfileScreen" ne crée et ne stocke aucun état principal. Il reçoit tout ce qu'il affiche dans le paramètre "uiState", et il reçoit les actions de l'utilisateur sous forme de callbacks :
"onSearchQueryChange", "onToggleFavoriteFilter", "onFavoriteClick" et "onContactClick".
Quand l'utilisateur tape une recherche ou clique sur un coeur, l'écran se contente d'appeler le callback : ce n'est pas lui qui décide comment l'état est stocké ni modifié.
C'est pour cela que les previews peuvent l'afficher avec n'importe quel état, sans ViewModel.

## 6. ViewModel
'Quel est le rôle de votre ViewModel dans cette application ?'

"ProfileViewModel" est le propriétaire de l'état principal de l'écran. Il contient le "ProfileUiState" et expose trois actions :
- "onSearchQueryChange(query)" : met à jour le texte de recherche ;
- "onToggleFavoriteFilter()" : active ou désactive le filtre « favoris uniquement » ;
- "onFavoriteClick(projectId)" : ajoute le projet aux favoris, ou le retire s'il y est déjà.

Après chaque action, il recalcule la liste "visibleProjects" avec la fonction "filterProjects" (recherche dans le titre, la description et les technologies, puis filtre favoris).
Le ViewModel ne dépend d'aucun composant Compose.

## 7. StateFlow
'Comment l'interface est-elle informée lorsqu'un état change ?'

Dans le ViewModel, l'état est stocké dans un "MutableStateFlow" privé : lui seul peut le modifier.
Il expose une version publique en lecture seule, "uiState", de type "StateFlow".
Dans "ProfileContainer", "viewModel.uiState.collectAsState()" observe ce flux.
Quand le ViewModel publie un nouvel état (par exemple après un clic sur un coeur), Compose reçoit la nouvelle valeur et recompose automatiquement l'écran : le coeur, la liste et le compteur se mettent à jour sans autre code.

Le cycle complet est  :

Ecran --> ViewModel --> StateFlow --> Ecran

## 8. Organisation du code

- ProfileViewModel (ProfileViewModel.kt) = gère l'état principal et les actions de recherche, de filtre et de favoris
- filterProjects (ProfileViewModel.kt) = filtre les projets selon la recherche et les favoris
- ProfileUiState (ProfileUiState.kt) = regroupe tout l'état de l'écran dans une seule classe
- ProfileContainer (MainActivity.kt) = récupère le ViewModel, collecte le StateFlow et transmet l'état et les callbacks à l'écran
- ProfileScreen (MainActivity.kt) = écran principal stateless qui affiche l'état reçu dans une LazyColumn
- ProjectSearchBar (MainActivity.kt) = champ de recherche
- ProjectFilterRow (MainActivity.kt) = nombre de projets affichés et filtre « Favoris uniquement »
- ProjectCard (MainActivity.kt) = carte d'un projet et son bouton favori
- ContactSection (MainActivity.kt) = zone de contact repliable avec un état local rememberSaveable
- ProfileHeader et AboutSection et SkillCard (MainActivity.kt) = composants d'affichage du profil
- ProfileData.kt (dossier data) = modèles DeveloperProfile et Project et Skill, et données locales
- ui/theme (Color.kt et Type.kt et Theme.kt) = thème Material 3 clair et sombre

## 9. Capture d'écran

Ecran au lancement :

Ecran au lancement : screenshots/interactif-accueil.png

Recherche et favoris uniquement :

Recherche et favoris : screenshots/interactif-favoris.png

## Previews
- '"ProfileScreenDefaultPreview"' (thème clair) : recherche vide, tous les projets affichés, aucun favori.
- '"ProfileScreenFilteredPreview"' (thème sombre) : recherche « Kotlin », filtre favoris activé, trois projets favoris (dont un masqué par la recherche).

Les deux previews appellent directement le composable stateless "ProfileScreen" avec un "ProfileUiState" construit à la main : elles ne dépendent pas du ViewModel.