# Smart Daily Expense Tracker

This is my submission for the Assignment project

## ✨ Features Implemented

####  📱 Core Screens & Flows
1. **Expense Entry Screen** : Input Fields , Categories, Receipt Image(Upload functionality with image preview), Real-time Validation,  Real-time Total

2. **Expense List Screen (My Expenses)**: Today's view, Date filtering, Grouping options, comprehensive expense item, preview bill image, edit entry, share as text message, share as pdf

3. **Expense Report Screen**:  Category-wise analysis, Payment method analysis, Top purchases, Monthly expenses

#### 🏗️ Architecture & State Management

- **MVI Architecture**: ViewModel + StateFlow, Clean Architecture, Repository Pattern, Navigation

- **Data Layer**: Room Database, Remote API, Offline-First

- **Modern Design UI/UX**: Material Design 3, Jetpack Compose, Custom Themes

- **Dependencies & Libraries**: Jetpack Compose, Hilt, Room, Retrofit, Coil, Charty, Navigation Compose, Timber,Room Database,


#### 🚀 Project Structure


```
app/src/main/java/com/expense/tracker/
├── commons/                 # Shared utilities and components
├── data/                   # Data layer (cache, remote, use cases)
├── ui/                     # UI layer
│   ├── core/              # Core UI components and navigation
│   └── features/          # Feature-specific screens
│       ├── add/           # Expense entry feature
│       ├── dashboard/     # Main dashboard and reports
│       └── preview/       # Expense preview
└── ExpenseTrackerApp.kt   # Application class
```


## 🤖 AI Usage Summary

1. I used AI for backend scheme generation and certain  challanges during feature development.
2. I used ChatGPT  free version to interact and ask questions. I also tried cursor and `bolt.new` but those were context based ai tools which do claim better results in generating code files, but they were generating obsolete or non buildable code files
3. I used my self knowledge and hobby project codebases as starter templates. once I had created a proper structure, I then interacted with GPT to help me solve problems on the go. Even Cursor was able to generate  Boiler Plate codes once the structure was ready
4. I have added a few queries I ran in AI Prompts file mentioned below 

## 📱 Deliverables
1. Demo Video : [CHECK HERE](../media/expense_tracker.mp4)
2. apk : [CHECK HERE](../media/app-debug.apk)
3. backend : [STATIC JSON ON GITHUB](https://raw.githubusercontent.com/root-ansh/misc_test_server/refs/heads/master/expenses/backend.json)
4. resume : [CHECK HERE](../media/ansh.sachdeva.pdf)
5. AI Prompts : [CHECK HERE](../media/user_prompt_log.log)

## 🎯 Assignment Checklist
TODO
- ✅ Expense Entry Screen with all required fields
- ✅ Expense List Screen with filtering and grouping
- ✅ Expense Report Screen with charts
- ✅ Real-time validation and animations
- ✅ Navigation between screens
- ✅ Local data persistence


## 🔮 Future Enhancements
Dark Theme, Smoother Animations, better caching

