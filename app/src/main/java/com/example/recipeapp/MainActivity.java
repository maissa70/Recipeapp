package com.example.recipeapp;
import android.content.Intent;
import android.content.Context;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.recipeapp.adapter.CalendarDayAdapter;
import com.example.recipeapp.adapter.FavoriteModernAdapter;
import com.example.recipeapp.adapter.RecipeAdapter;
import com.example.recipeapp.adapter.RecipeHorizontalAdapter;
import com.example.recipeapp.adapter.SavedRestaurantAdapter;
import com.example.recipeapp.model.CalendarDay;
import com.example.recipeapp.model.FavoriteRecipe;
import com.example.recipeapp.model.RecipeApiModel;
import com.example.recipeapp.model.SavedRestaurant;
import com.example.recipeapp.viewmodel.AuthViewModel;
import com.example.recipeapp.viewmodel.FavoritesViewModel;
import com.example.recipeapp.viewmodel.RecipesViewModel;
import com.example.recipeapp.viewmodel.SavedRestaurantsViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements
        RecipeAdapter.OnRecipeClickListener,
        RecipeAdapter.OnFavoriteToggleListener,
        FavoriteModernAdapter.OnFavoriteActionListener {

    // ViewModels
    private RecipesViewModel recipesViewModel;
    private FavoritesViewModel favoritesViewModel;
    private AuthViewModel authViewModel;
    private SavedRestaurantsViewModel savedRestaurantsViewModel;

    // Navigation
    private FrameLayout mainContentContainer;
    private BottomNavigationView bottomNavigation;
    private EditText etSearch;

    // ── Vues HOME ──────────────────────────────────────────
    private View homeView;
    private SwipeRefreshLayout swipeRefreshHome;
    private TextView tvGreeting, tvUserName, tvCurrentMonth;
    private RecyclerView rvCalendarDays;
    private CalendarDayAdapter calendarAdapter;
    private LinearProgressIndicator progressCalories;
    private TextView tvCaloriesConsumed, tvCaloriesPercent;
    private TextView tvProteinStat, tvCarbsStat, tvFatStat;
    private View layoutSkeletonRecipe, layoutRecipeOfDayContent;
    private android.widget.ImageView ivRecipeOfDay;
    private TextView tvRecipeOfDayTitle, tvRecipeOfDayCalories, tvRecipeOfDayTime;
    private com.google.android.material.button.MaterialButton btnViewRecipeOfDay;
    private TextView tvRefreshRecipeOfDay;
    private RecyclerView rvPopularRecipes, rvFavoritesPreview, rvRestaurantsPreview;
    private View cardNoFavorites;
    private RecipeApiModel currentRecipeOfDay = null;

    // ── Vues RECETTES (onglet search) ──────────────────────
    private View recipesView;
    private RecyclerView recyclerViewRecipes;
    private RecipeAdapter recipeAdapter;
    private SwipeRefreshLayout swipeRefreshRecipes;
    private ProgressBar progressRecipes;
    private LinearLayout layoutEmpty, layoutError;

    // ── Vues FAVORIS ───────────────────────────────────────
    private View favoritesView;
    private RecyclerView recyclerViewFavorites;
    private FavoriteModernAdapter favoriteModernAdapter;
    private EditText etSearchFavorites;
    private ChipGroup chipGroupFavFilter;
    private TextView tvFavCount;
    private LinearLayout layoutFavoritesEmpty;
    private List<FavoriteRecipe> allFavoritesList = new ArrayList<>();

    // ── Vues RESTAURANTS ───────────────────────────────────
    private View restaurantsView;
    private SavedRestaurantAdapter savedRestaurantAdapter;
    private TextView tvNoSavedRestaurants;
    private List<SavedRestaurant> allSavedRestaurants = new ArrayList<>();
    private String currentRestaurantQuery = "";

    // Debounce
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        if (authViewModel.getUserLiveData().getValue() == null) {
            goToLoginAndFinish();
            return;
        }

        recipesViewModel = new ViewModelProvider(this).get(RecipesViewModel.class);
        favoritesViewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);
        savedRestaurantsViewModel = new ViewModelProvider(this).get(SavedRestaurantsViewModel.class);

        Toolbar toolbar = findViewById(R.id.topAppBarMain);
        setSupportActionBar(toolbar);

        mainContentContainer = findViewById(R.id.mainContentContainer);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        etSearch = findViewById(R.id.etSearch);

        initFavoritesView();
        initRestaurantsView();

        // Afficher HOME par défaut
        showHome();
        bottomNavigation.setSelectedItemId(R.id.nav_recipes);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_recipes) {
                showHome(); return true;
            } else if (id == R.id.nav_favorites) {
                showFavorites(); return true;
            } else if (item.getItemId() == R.id.nav_restaurants) {
                showRestaurants(); return true;
            }
            return false;
        });

        setupGlobalSearch();
    }

    // ══════════════════════════════════════════════════════
    // 🏠 HOME
    // ══════════════════════════════════════════════════════

    private void initHomeIfNeeded() {
        if (homeView != null) return;

        homeView = getLayoutInflater().inflate(R.layout.layout_home, mainContentContainer, false);

        swipeRefreshHome = homeView.findViewById(R.id.swipeRefreshHome);
        tvGreeting = homeView.findViewById(R.id.tvGreeting);
        tvUserName = homeView.findViewById(R.id.tvUserName);
        tvCurrentMonth = homeView.findViewById(R.id.tvCurrentMonth);
        rvCalendarDays = homeView.findViewById(R.id.rvCalendarDays);
        progressCalories = homeView.findViewById(R.id.progressCalories);
        tvCaloriesConsumed = homeView.findViewById(R.id.tvCaloriesConsumed);
        tvCaloriesPercent = homeView.findViewById(R.id.tvCaloriesPercent);
        tvProteinStat = homeView.findViewById(R.id.tvProteinStat);
        tvCarbsStat = homeView.findViewById(R.id.tvCarbsStat);
        tvFatStat = homeView.findViewById(R.id.tvFatStat);
        layoutSkeletonRecipe = homeView.findViewById(R.id.layoutSkeletonRecipe);
        layoutRecipeOfDayContent = homeView.findViewById(R.id.layoutRecipeOfDayContent);
        ivRecipeOfDay = homeView.findViewById(R.id.ivRecipeOfDay);
        tvRecipeOfDayTitle = homeView.findViewById(R.id.tvRecipeOfDayTitle);
        tvRecipeOfDayCalories = homeView.findViewById(R.id.tvRecipeOfDayCalories);
        tvRecipeOfDayTime = homeView.findViewById(R.id.tvRecipeOfDayTime);
        btnViewRecipeOfDay = homeView.findViewById(R.id.btnViewRecipeOfDay);
        tvRefreshRecipeOfDay = homeView.findViewById(R.id.tvRefreshRecipeOfDay);
        rvPopularRecipes = homeView.findViewById(R.id.recyclerViewPopularRecipes);
        rvFavoritesPreview = homeView.findViewById(R.id.recyclerViewFavoritesPreview);
        rvRestaurantsPreview = homeView.findViewById(R.id.recyclerViewRestaurantsPreview);
        cardNoFavorites = homeView.findViewById(R.id.cardNoFavorites);

        setupHeader();
        setupCalendar();
        setupNutritionCard();
        setupRecipeOfDay();
        setupPopularRecipesSection();
        setupFavoritesPreviewSection();
        setupRestaurantsPreviewSection();

        swipeRefreshHome.setColorSchemeResources(R.color.md_theme_primary);
        swipeRefreshHome.setOnRefreshListener(() -> {
            currentRecipeOfDay = null;
            recipesViewModel.loadRecipes(15, null, null);
            new Handler(Looper.getMainLooper()).postDelayed(() -> swipeRefreshHome.setRefreshing(false), 1500);
        });

        homeView.findViewById(R.id.tvSeeAllPopular).setOnClickListener(v -> bottomNavigation.setSelectedItemId(R.id.nav_recipes));
        homeView.findViewById(R.id.tvSeeAllFavorites).setOnClickListener(v -> bottomNavigation.setSelectedItemId(R.id.nav_favorites));
        homeView.findViewById(R.id.tvSeeAllRestaurants).setOnClickListener(v -> bottomNavigation.setSelectedItemId(R.id.nav_restaurants));

        // ==================== GESTION LISTE DE COURSES + PLANIFICATEUR ====================
        View tvManage = homeView.findViewById(R.id.tvManageShoppingList);
        if (tvManage != null) {
            // Clic court → Liste de courses
            tvManage.setOnClickListener(v -> {
                startActivity(new Intent(MainActivity.this, ShoppingListActivity.class));
            });

            // Clic long → Planificateur de repas (Calendrier)
            tvManage.setOnLongClickListener(v -> {
                startActivity(new Intent(MainActivity.this, MealPlannerActivity.class));
                return true;
            });
        }

        View btnExplore = homeView.findViewById(R.id.btnExploreRecipes);
        if (btnExplore != null) btnExplore.setOnClickListener(v -> {
            bottomNavigation.setSelectedItemId(R.id.nav_recipes);
        });
    }

    private void showHome() {
        initHomeIfNeeded();
        mainContentContainer.removeAllViews();
        mainContentContainer.addView(homeView);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(R.string.app_name);
        if (etSearch != null) etSearch.setHint("Rechercher une recette...");
    }

    private void setupHeader() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting = hour < 12 ? "Bonjour ☀️" : hour < 18 ? "Bon après-midi 🌤" : "Bonsoir 🌙";
        tvGreeting.setText(greeting);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName();
            if (name != null && !name.isEmpty()) {
                tvUserName.setText(name.split(" ")[0]);
            } else if (user.getEmail() != null) {
                String emailName = user.getEmail().split("@")[0];
                emailName = emailName.substring(0, 1).toUpperCase() + emailName.substring(1);
                tvUserName.setText(emailName);
            }
        }

        String month = new SimpleDateFormat("MMMM yyyy", Locale.FRENCH).format(Calendar.getInstance().getTime());
        month = month.substring(0, 1).toUpperCase() + month.substring(1);
        tvCurrentMonth.setText(month);
    }

    private void setupCalendar() {
        List<CalendarDay> days = buildWeekDays();
        calendarAdapter = new CalendarDayAdapter(days, pos -> calendarAdapter.setSelectedPosition(pos));
        rvCalendarDays.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCalendarDays.setAdapter(calendarAdapter);

        for (int i = 0; i < days.size(); i++) {
            if (days.get(i).isToday()) {
                calendarAdapter.setSelectedPosition(i);
                rvCalendarDays.scrollToPosition(Math.max(0, i - 1));
                break;
            }
        }
    }

    private List<CalendarDay> buildWeekDays() {
        List<CalendarDay> result = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int offset = (dow == Calendar.SUNDAY) ? -6 : -(dow - Calendar.MONDAY);
        cal.add(Calendar.DAY_OF_MONTH, offset);

        Calendar today = Calendar.getInstance();
        SimpleDateFormat fmtName = new SimpleDateFormat("EEE", Locale.FRENCH);
        SimpleDateFormat fmtNum  = new SimpleDateFormat("d", Locale.FRENCH);

        for (int i = 0; i < 7; i++) {
            String dayName = fmtName.format(cal.getTime());
            dayName = dayName.substring(0, 1).toUpperCase() + dayName.substring(1, Math.min(3, dayName.length()));
            String dayNum = fmtNum.format(cal.getTime());
            boolean isToday = cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) && cal.get(Calendar.YEAR) == today.get(Calendar.YEAR);
            result.add(new CalendarDay(dayName, dayNum, isToday, (i == 1 || i == 3 || i == 5)));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return result;
    }

    private void setupNutritionCard() {
        int consumed = 1200, goal = 2000;
        int percent = (int) ((consumed / (float) goal) * 100);
        tvCaloriesPercent.setText(getString(R.string.calories_percent, percent));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            progressCalories.setProgress(percent, true);
        } else {
            progressCalories.setProgress(percent);
        }
        tvCaloriesConsumed.setText(String.valueOf(consumed));
        tvProteinStat.setText("45g");
        tvCarbsStat.setText("120g");
        tvFatStat.setText("38g");
    }

    private void setupRecipeOfDay() {
        layoutSkeletonRecipe.setVisibility(View.VISIBLE);
        layoutRecipeOfDayContent.setVisibility(View.GONE);

        recipesViewModel.getRecipes().observe(this, recipes -> {
            if (recipes == null || recipes.isEmpty()) return;
            if (currentRecipeOfDay == null) {
                currentRecipeOfDay = recipes.get(new Random().nextInt(Math.min(10, recipes.size())));
            }
            displayRecipeOfDay(currentRecipeOfDay);
        });

        tvRefreshRecipeOfDay.setOnClickListener(v -> {
            v.animate().rotation(v.getRotation() + 360).setDuration(500).start();
            List<RecipeApiModel> list = recipesViewModel.getRecipes().getValue();
            if (list != null && !list.isEmpty()) {
                currentRecipeOfDay = list.get(new Random().nextInt(list.size()));
                displayRecipeOfDay(currentRecipeOfDay);
            }
        });
    }

    private void displayRecipeOfDay(RecipeApiModel recipe) {
        layoutSkeletonRecipe.animate().alpha(0f).setDuration(250).withEndAction(() -> {
            layoutSkeletonRecipe.setVisibility(View.GONE);
            layoutRecipeOfDayContent.setVisibility(View.VISIBLE);
            layoutRecipeOfDayContent.setAlpha(0f);
            layoutRecipeOfDayContent.animate().alpha(1f).setDuration(300).start();
        }).start();

        Glide.with(this).load(recipe.getImage()).placeholder(R.drawable.ic_recipe_placeholder).centerCrop().transition(DrawableTransitionOptions.withCrossFade(400)).into(ivRecipeOfDay);
        tvRecipeOfDayTitle.setText(recipe.getTitle());
        tvRecipeOfDayCalories.setText(recipe.getCalories() > 0 ? String.format(Locale.FRENCH, "🔥 %d kcal", recipe.getCalories()) : "🔥 -- kcal");
        tvRecipeOfDayTime.setText("⏱️ 30 min");

        btnViewRecipeOfDay.setOnClickListener(v -> {
            Intent intent = new Intent(this, RecipeDetailsActivity.class);
            intent.putExtra("recipe_id", recipe.getId());
            intent.putExtra("recipe_title", recipe.getTitle());
            intent.putExtra("recipe_image", recipe.getImage());
            startActivity(intent);
        });
    }

    private void setupPopularRecipesSection() {
        RecipeHorizontalAdapter adapter = new RecipeHorizontalAdapter(this::onRecipeClick);
        rvPopularRecipes.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvPopularRecipes.setAdapter(adapter);
        recipesViewModel.getRecipes().observe(this, recipes -> {
            if (recipes != null) adapter.setRecipes(recipes);
        });
    }

    private void setupFavoritesPreviewSection() {
        RecipeHorizontalAdapter previewAdapter = new RecipeHorizontalAdapter(this::onRecipeClick);
        rvFavoritesPreview.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvFavoritesPreview.setAdapter(previewAdapter);

        favoritesViewModel.getFavorites().observe(this, favs -> {
            boolean empty = (favs == null || favs.isEmpty());
            cardNoFavorites.setVisibility(empty ? View.VISIBLE : View.GONE);
            rvFavoritesPreview.setVisibility(empty ? View.GONE : View.VISIBLE);

            if (!empty) {
                List<RecipeApiModel> previews = new ArrayList<>();
                int limit = Math.min(favs.size(), 5);
                for (int i = 0; i < limit; i++) {
                    FavoriteRecipe f = favs.get(i);
                    RecipeApiModel m = new RecipeApiModel();
                    m.setId(f.getId());
                    m.setTitle(f.getTitle());
                    m.setImage(f.getImage());
                    m.setCalories((int) f.getCalories());
                    previews.add(m);
                }
                previewAdapter.setRecipes(previews);
            }
        });
    }

    private void setupRestaurantsPreviewSection() {
        savedRestaurantAdapter = new SavedRestaurantAdapter(new SavedRestaurantAdapter.OnSavedRestaurantListener() {
            @Override public void onCallClick(SavedRestaurant r) { openDialer(r.getPhone()); }
            @Override public void onLongClick(SavedRestaurant r) {}
        });
        rvRestaurantsPreview.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvRestaurantsPreview.setAdapter(savedRestaurantAdapter);
        savedRestaurantsViewModel.getRestaurants().observe(this, list -> {
            if (list != null) savedRestaurantAdapter.setRestaurants(list.subList(0, Math.min(list.size(), 3)));
        });
    }

    // ══════════════════════════════════════════════════════
    // ❤️ FAVORIS
    // ══════════════════════════════════════════════════════

    private void initFavoritesView() {
        favoritesView = getLayoutInflater().inflate(R.layout.layout_favorites, mainContentContainer, false);
        recyclerViewFavorites = favoritesView.findViewById(R.id.recyclerViewFavorites);
        etSearchFavorites    = favoritesView.findViewById(R.id.etSearchFavorites);
        chipGroupFavFilter   = favoritesView.findViewById(R.id.chipGroupFavFilter);
        tvFavCount           = favoritesView.findViewById(R.id.tvFavCount);
        layoutFavoritesEmpty = favoritesView.findViewById(R.id.layoutFavoritesEmpty);

        favoriteModernAdapter = new FavoriteModernAdapter(this);
        recyclerViewFavorites.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFavorites.setAdapter(favoriteModernAdapter);

        ItemTouchHelper swipeHelper = FavoriteModernAdapter.buildSwipeHelper(favoriteModernAdapter, this);
        swipeHelper.attachToRecyclerView(recyclerViewFavorites);

        favoritesViewModel.getFavorites().observe(this, favs -> {
            allFavoritesList = favs != null ? favs : new ArrayList<>();
            applyFavoriteFilter();
        });

        if (etSearchFavorites != null) {
            etSearchFavorites.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
                @Override public void afterTextChanged(Editable s) {}
                @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                    favoriteModernAdapter.filter(s.toString());
                    updateFavCount();
                }
            });
        }

        chipGroupFavFilter.setOnCheckedStateChangeListener((group, checkedIds) -> applyFavoriteFilter());
        View btnSort = favoritesView.findViewById(R.id.btnSortFavorites);
        if (btnSort != null) btnSort.setOnClickListener(this::showSortMenu);
        View btnGoExplore = favoritesView.findViewById(R.id.btnGoExplore);
        if (btnGoExplore != null) btnGoExplore.setOnClickListener(v -> bottomNavigation.setSelectedItemId(R.id.nav_recipes));
    }

    private void applyFavoriteFilter() {
        int checkedId = chipGroupFavFilter.getCheckedChipId();
        String query = etSearchFavorites != null && etSearchFavorites.getText() != null ? etSearchFavorites.getText().toString() : "";
        List<FavoriteRecipe> filtered = new ArrayList<>(allFavoritesList);

        String lower = query.toLowerCase();
        Iterator<FavoriteRecipe> it = filtered.iterator();
        while (it.hasNext()) {
            FavoriteRecipe f = it.next();
            boolean keep = true;
            if (checkedId == R.id.chipFavHealthy) {
                if (f.getCalories() <= 0 || f.getCalories() >= 400) keep = false;
            } else if (checkedId == R.id.chipFavLowCal) {
                if (f.getCalories() <= 0 || f.getCalories() >= 300) keep = false;
            }
            if (keep && !lower.isEmpty()) {
                if (!f.getTitle().toLowerCase().contains(lower)) keep = false;
            }
            if (!keep) it.remove();
        }

        favoriteModernAdapter.setFavorites(filtered);
        updateFavCount();
        boolean empty = filtered.isEmpty();
        layoutFavoritesEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerViewFavorites.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void updateFavCount() {
        int count = favoriteModernAdapter.getItemCount();
        if (tvFavCount != null) tvFavCount.setText(getString(R.string.recipe_count, count, count > 1 ? "s" : ""));
        TextView tvFavoritesCount = favoritesView.findViewById(R.id.tvFavoritesCount);
        if (tvFavoritesCount != null) tvFavoritesCount.setText(getString(R.string.favorites_saved_count, count, count > 1 ? "s" : "", count > 1 ? "s" : ""));
    }

    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, "Par nom A→Z");
        menu.getMenu().add(0, 2, 0, "Par calories ↑");
        menu.getMenu().add(0, 3, 0, "Par calories ↓");
        menu.setOnMenuItemClickListener(item -> {
            List<FavoriteRecipe> sorted = new ArrayList<>(allFavoritesList);
            if (item.getItemId() == 1) Collections.sort(sorted, (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
            else if (item.getItemId() == 2) Collections.sort(sorted, (a, b) -> Double.compare(a.getCalories(), b.getCalories()));
            else if (item.getItemId() == 3) Collections.sort(sorted, (a, b) -> Double.compare(b.getCalories(), a.getCalories()));
            favoriteModernAdapter.setFavorites(sorted);
            return true;
        });
        menu.show();
    }

    private void showFavorites() {
        mainContentContainer.removeAllViews();
        mainContentContainer.addView(favoritesView);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("❤️ Mes Favoris");
        if (etSearch != null) {
            etSearch.setHint("Rechercher dans les favoris...");
            etSearch.setText("");
        }
    }

    @Override public void onFavoriteClick(FavoriteRecipe recipe) {
        Intent intent = new Intent(this, RecipeDetailsActivity.class);
        intent.putExtra("recipe_id", recipe.getId());
        intent.putExtra("recipe_title", recipe.getTitle());
        intent.putExtra("recipe_image", recipe.getImage());
        startActivity(intent);
    }

    @Override public void onFavoriteDelete(FavoriteRecipe recipe, int position) {
        favoritesViewModel.removeFavorite(recipe);
        Snackbar.make(mainContentContainer, "\"" + recipe.getTitle() + "\" supprimé", Snackbar.LENGTH_LONG).setAction("Annuler", v -> favoritesViewModel.addFavorite(recipe)).show();
    }

    @Override public void onHeartClick(FavoriteRecipe recipe) {
        new AlertDialog.Builder(this).setTitle("Supprimer des favoris ?").setMessage(recipe.getTitle()).setPositiveButton("Supprimer", (d, w) -> {
            favoritesViewModel.removeFavorite(recipe);
            Snackbar.make(mainContentContainer, "Retiré des favoris", Snackbar.LENGTH_SHORT).show();
        }).setNegativeButton("Annuler", null).show();
    }

    // ══════════════════════════════════════════════════════
    // RECETTES
    // ══════════════════════════════════════════════════════

    private void initRecipesViewIfNeeded() {
        if (recipesView != null) return;
        recipesView = getLayoutInflater().inflate(R.layout.layout_recipes, mainContentContainer, false);
        recyclerViewRecipes = recipesView.findViewById(R.id.recyclerViewRecipes);
        swipeRefreshRecipes = recipesView.findViewById(R.id.swipeRefreshRecipes);
        progressRecipes     = recipesView.findViewById(R.id.progressRecipes);
        layoutEmpty         = recipesView.findViewById(R.id.layoutEmpty);
        layoutError         = recipesView.findViewById(R.id.layoutError);

        recyclerViewRecipes.setLayoutManager(new LinearLayoutManager(this));
        recipeAdapter = new RecipeAdapter(this, favoritesViewModel, this, this);
        recyclerViewRecipes.setAdapter(recipeAdapter);

        swipeRefreshRecipes.setOnRefreshListener(() -> recipesViewModel.searchRecipes(etSearch.getText().toString().trim(), null));
        recipesViewModel.getState().observe(this, state -> {
            swipeRefreshRecipes.setRefreshing(false);
            progressRecipes.setVisibility(state == RecipesViewModel.State.LOADING ? View.VISIBLE : View.GONE);
            layoutEmpty.setVisibility(state == RecipesViewModel.State.EMPTY ? View.VISIBLE : View.GONE);
            layoutError.setVisibility(state == RecipesViewModel.State.ERROR ? View.VISIBLE : View.GONE);
            recyclerViewRecipes.setVisibility(state == RecipesViewModel.State.SUCCESS ? View.VISIBLE : View.GONE);
        });
        recipesViewModel.getRecipes().observe(this, recipes -> { if (recipes != null) recipeAdapter.setRecipes(recipes); });
    }

    @Override public void onRecipeClick(RecipeApiModel recipe) {
        Intent intent = new Intent(this, RecipeDetailsActivity.class);
        intent.putExtra("recipe_id", recipe.getId());
        intent.putExtra("recipe_title", recipe.getTitle());
        intent.putExtra("recipe_image", recipe.getImage());
        startActivity(intent);
    }

    @Override public void onFavoriteToggle(RecipeApiModel recipe, boolean isFavorite) {
        if (isFavorite) {
            favoritesViewModel.addFavorite(new FavoriteRecipe(recipe.getId(), recipe.getTitle(), recipe.getImage(), recipe.getCalories()));
            Snackbar.make(mainContentContainer, "❤ Ajouté aux favoris", Snackbar.LENGTH_SHORT).show();
        } else {
            favoritesViewModel.removeFavoriteById(recipe.getId());
            Snackbar.make(mainContentContainer, "Retiré des favoris", Snackbar.LENGTH_SHORT).setAction("Annuler", v -> favoritesViewModel.addFavorite(new FavoriteRecipe(recipe.getId(), recipe.getTitle(), recipe.getImage(), recipe.getCalories()))).show();
        }
    }

    // ══════════════════════════════════════════════════════
    // RESTAURANTS
    // ══════════════════════════════════════════════════════

    private void initRestaurantsView() {
        restaurantsView = getLayoutInflater().inflate(R.layout.layout_restaurants, mainContentContainer, false);
        RecyclerView recyclerViewSavedRestaurants = restaurantsView.findViewById(R.id.recyclerViewSavedRestaurants);
        tvNoSavedRestaurants = restaurantsView.findViewById(R.id.tvNoSavedRestaurants);
        FloatingActionButton fabAdd = restaurantsView.findViewById(R.id.fabAddRestaurant);

        recyclerViewSavedRestaurants.setLayoutManager(new LinearLayoutManager(this));
        SavedRestaurantAdapter adapter = new SavedRestaurantAdapter(new SavedRestaurantAdapter.OnSavedRestaurantListener() {
            @Override public void onCallClick(SavedRestaurant r) { openDialer(r.getPhone()); }
            @Override public void onLongClick(SavedRestaurant r) {
                new AlertDialog.Builder(MainActivity.this).setTitle("Supprimer").setMessage("Supprimer \"" + r.getName() + "\" ?").setPositiveButton("Supprimer", (d, w) -> {
                    savedRestaurantsViewModel.deleteRestaurant(r);
                    Snackbar.make(mainContentContainer, "Restaurant supprimé", Snackbar.LENGTH_SHORT).setAction("Annuler", v -> savedRestaurantsViewModel.addRestaurant(r)).show();
                }).setNegativeButton("Annuler", null).show();
            }
        });
        recyclerViewSavedRestaurants.setAdapter(adapter);

        savedRestaurantsViewModel.getRestaurants().observe(this, list -> {
            allSavedRestaurants = list != null ? list : new ArrayList<>();
            applyRestaurantFilter(currentRestaurantQuery);
            adapter.setRestaurants(allSavedRestaurants);
            tvNoSavedRestaurants.setVisibility(allSavedRestaurants.isEmpty() ? View.VISIBLE : View.GONE);
        });

        if (fabAdd != null) fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddEditRestaurantActivity.class)));
    }

    private void showRestaurants() {
        mainContentContainer.removeAllViews();
        mainContentContainer.addView(restaurantsView);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("📍 Restaurants");
        if (etSearch != null) {
            etSearch.setHint("Rechercher un restaurant...");
            etSearch.setText("");
        }
    }

    private void applyRestaurantFilter(String query) {
        currentRestaurantQuery = query != null ? query : "";
        // Logic for filtering restaurants
    }

    private void openDialer(String phone) {
        Intent intent = new Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:" + phone));
        startActivity(intent);
    }

    private void setupGlobalSearch() {
        if (etSearch == null) return;
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String q = etSearch.getText().toString().trim();
                int sel = bottomNavigation.getSelectedItemId();
                if (sel == R.id.nav_recipes) {
                    initRecipesViewIfNeeded();
                    mainContentContainer.removeAllViews();
                    mainContentContainer.addView(recipesView);
                    recipesViewModel.searchRecipes(q, null);
                } else if (sel == R.id.nav_favorites) {
                    if (etSearchFavorites != null) etSearchFavorites.setText(q);
                } else if (sel == R.id.nav_restaurants) {
                    applyRestaurantFilter(q);
                }
                hideKeyboard(v);
                return true;
            }
            return false;
        });
    }

    private void hideKeyboard(View v) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_my_recipes) {
            startActivity(new Intent(this, MyRecipesActivity.class));
            return true;
        }
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (id == R.id.action_logout) {
            new AlertDialog.Builder(this).setTitle("Déconnexion").setMessage("Voulez-vous vraiment vous déconnecter ?").setPositiveButton("Déconnecter", (d, w) -> {
                authViewModel.logout();
                goToLoginAndFinish();
            }).setNegativeButton("Annuler", null).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void goToLoginAndFinish() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
    }
}
