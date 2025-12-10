#include <Arduino.h>
#include <WiFi.h>
#include <HTTPClient.h>
#include <SPI.h>
#include <MFRC522.h>
#include <ArduinoJson.h>

// Pin Definitions
#define SS_PIN    5     // RC522 SDA/SS
#define RST_PIN   22    // RC522 RST
#define BUZZER_PIN 4    // Buzzer pin

const char* ssid = "JioFiber-Jio5g";
const char* password = "78907890";


const char* serverUrl = "http://192.168.29.73:8081/api/attendance/";

// RFID Reader
MFRC522 mfrc522(SS_PIN, RST_PIN);

// Variables
String lastCardUID = "";
unsigned long lastScanTime = 0;
const unsigned long SCAN_DELAY = 3000; // 3 seconds between scans


void connectWiFi();
void beep(int times, int duration);
String getCardUID();
void processAttendance(String cardUID);


void setup() {
  Serial.begin(115200);
  Serial.println("\n\n=== RFID Attendance System Starting ===");
  
  // Initialize Buzzer
  pinMode(BUZZER_PIN, OUTPUT);
  digitalWrite(BUZZER_PIN, LOW);
  
  // Initialize SPI and RFID
  SPI.begin();
  mfrc522.PCD_Init();
  delay(100);
  
  Serial.println("RFID Reader initialized");
  mfrc522.PCD_DumpVersionToSerial();
  
  // Connect to WiFi
  connectWiFi();
  
  // Startup beep
  beep(1, 200);
  
  Serial.println("=== System Ready - Please scan RFID card ===\n");
}

void loop() {
  // Check WiFi connection
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("WiFi disconnected! Reconnecting...");
    connectWiFi();
  }
  
  // Check for new card
  if (!mfrc522.PICC_IsNewCardPresent()) {
    delay(100);
    return;
  }
  
  // Read card
  if (!mfrc522.PICC_ReadCardSerial()) {
    delay(100);
    return;
  }
  
  // Get card UID
  String cardUID = getCardUID();
  
  // Prevent duplicate scans
  if (cardUID == lastCardUID && (millis() - lastScanTime) < SCAN_DELAY) {
    Serial.println("Same card scanned too quickly. Please wait...");
    mfrc522.PICC_HaltA();
    return;
  }
  
  lastCardUID = cardUID;
  lastScanTime = millis();
  
  Serial.println("\n--- Card Detected ---");
  Serial.print("UID: ");
  Serial.println(cardUID);
  
  // Send to backend and process response
  processAttendance(cardUID);
  
  // Halt PICC
  mfrc522.PICC_HaltA();
  mfrc522.PCD_StopCrypto1();
  
  delay(500);
}

void connectWiFi() {
  Serial.print("Connecting to WiFi: ");
  Serial.println(ssid);
  
  WiFi.begin(ssid, password);
  
  int attempts = 0;
  while (WiFi.status() != WL_CONNECTED && attempts < 20) {
    delay(500);
    Serial.print(".");
    attempts++;
  }
  
  if (WiFi.status() == WL_CONNECTED) {
    Serial.println("\nWiFi Connected!");
    Serial.print("IP Address: ");
    Serial.println(WiFi.localIP());
  } else {
    Serial.println("\nWiFi Connection Failed!");
    Serial.println("Please check credentials and restart.");
  }
}

String getCardUID() {
  String uid = "";
  for (byte i = 0; i < mfrc522.uid.size; i++) {
    if (mfrc522.uid.uidByte[i] < 0x10) {
      uid += "0";
    }
    uid += String(mfrc522.uid.uidByte[i], HEX);
  }
  uid.toUpperCase();
  return uid;
}

void processAttendance(String cardUID) {
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("ERROR: No WiFi connection!");
    beep(3, 200); // Error beeps
    return;
  }
  
  HTTPClient http;
  String url = String(serverUrl) + cardUID;
  
  Serial.print("Sending request to: ");
  Serial.println(url);
  
  http.begin(url);
  http.addHeader("Content-Type", "application/json");
  
  int httpResponseCode = http.POST(""); // POST with empty body
  
  if (httpResponseCode > 0) {
    String response = http.getString();
    Serial.print("Response Code: ");
    Serial.println(httpResponseCode);
    Serial.print("Response: ");
    Serial.println(response);
    
    // Parse JSON response
    DynamicJsonDocument doc(1024);
    DeserializationError error = deserializeJson(doc, response);
    
    if (error) {
      Serial.print("JSON parsing failed: ");
      Serial.println(error.c_str());
      beep(3, 200); // Error beeps
      return;
    }
    
    String status = doc["status"] | "unknown";
    String message = doc["message"] | "No message";
    
    Serial.print("Status: ");
    Serial.println(status);
    Serial.print("Message: ");
    Serial.println(message);
    
    if (status == "granted") {
      // Access granted - Single beep
      Serial.println("✓ ACCESS GRANTED - Attendance Marked");
      beep(1, 500);
      // Here you could control a relay for gate/door
    } else if (status == "denied") {
      // Access denied - Multiple beeps
      Serial.println("✗ ACCESS DENIED - Fee Payment Required");
      beep(3, 200);
    } else if (status == "already_marked") {
      // Already marked today - Two beeps
      Serial.println("⚠ Attendance Already Marked Today");
      beep(2, 300);
    } else {
      // Unknown status
      Serial.println("? UNKNOWN STATUS");
      beep(3, 200);
    }
    
  } else {
    Serial.print("HTTP Error: ");
    Serial.println(httpResponseCode);
    Serial.println("Failed to connect to server!");
    beep(4, 150); // Server error beeps
  }
  
  http.end();
  Serial.println("--- Request Complete ---\n");
}

void beep(int count, int duration) {
  for (int i = 0; i < count; i++) {
    digitalWrite(BUZZER_PIN, HIGH);
    delay(duration);
    digitalWrite(BUZZER_PIN, LOW);
    if (i < count - 1) {
      delay(duration / 2);
    }
  }
}