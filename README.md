# 21P_UnitConverter

## Project Overview
This project is an Android Unit Converter app developed for SIT708 Task 2.1P.  
The app allows users to convert values between different units in three categories: Currency, Fuel, and Temperature.

## Features
- Select a conversion category using a spinner
- Choose source and destination units
- Enter a value to convert
- Display converted result
- Supports Currency, Fuel, and Temperature conversions

## Conversion Categories

### 1. Currency
Supported units:
- USD
- AUD
- EUR
- JPY
- GBP

### 2. Fuel
Supported conversions:
- mpg to km/L
- km/L to mpg
- gallon to liter
- liter to gallon
- nautical mile to kilometer
- kilometer to nautical mile

### 3. Temperature
Supported units:
- Celsius
- Fahrenheit
- Kelvin

## UI Structure
The app interface contains:
- Category section
- Input section
- Result section
- Convert button

Users first select a category, then choose the source and destination units, enter a value, and press the Convert button to see the result.

## Validation and Error Handling
The app includes the following validation:
- Empty input is not allowed
- Invalid numeric input is not allowed
- Negative values are not allowed for Currency and Fuel
- Same unit selection returns the original value
- Unsupported Fuel unit pairs show a Toast message

## Technologies Used
- Java
- Android Studio
- XML for UI design

## How to Run
1. Open the project in Android Studio
2. Sync Gradle files
3. Run the app on an emulator or Android device

## Notes
- Currency conversion uses fixed rates provided in the task
- The app is developed for learning purposes as part of SIT708

## Author
Jessica Yeung  
Deakin University  
SIT708 Mobile Application Development
