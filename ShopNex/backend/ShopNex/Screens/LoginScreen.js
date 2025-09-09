import React from "react";
import {
  View,
  Text,
  StyleSheet,
  TouchableOpacity,
  TextInput,
  Button,
  SafeAreaView,
  ScrollView,
  Platform,
} from "react-native";
import {
  FontAwesome,
  AntDesign,
  MaterialCommunityIcons,
  Entypo,
  Ionicons,
  FontAwesome5,
  FontAwesome6,
} from "@expo/vector-icons";

export default function LoginScreen() {
  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.login}>
        <Text style={styles.title}>Sign In / Join Free</Text>
        <TextInput
          style={styles.input}
          placeholder="Email"
          keyboardType="email-address"
          autoCapitalize="none"
        />

        <TouchableOpacity style={styles.button} onPress={() => {}}>
          <Text style={styles.buttonText}>Continue</Text>
        </TouchableOpacity>
        <TouchableOpacity>
          <Text style={styles.forgotPassword}>Trouble signing in?</Text>
        </TouchableOpacity>
        <Text style={styles.alternativeLogin}>Or join with</Text>
      </View>
      <ScrollView>
        <View style={{ justifyContent: "center", alignItems: "center" }}>
          <TouchableOpacity style={styles.SigninOptions}>
            <View style={{ flexDirection: "row", alignItems: "center" }}>
              <AntDesign name="apple1" size={24} color="black" />
              <Text style={[styles.SigninOptionsText, { marginLeft: 10 }]}>
                Apple
              </Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity style={styles.SigninOptions}>
            <View style={{ flexDirection: "row", alignItems: "center" }}>
              <Entypo name="facebook-with-circle" size={24} color="black" />
              <Text style={[styles.SigninOptionsText, { marginLeft: 10 }]}>
                Facebook
              </Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity style={styles.SigninOptions}>
            <View style={{ flexDirection: "row", alignItems: "center" }}>
              <FontAwesome name="google" size={24} color="#000" />
              <Text style={[styles.SigninOptionsText, { marginLeft: 10 }]}>
                Google
              </Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity style={styles.SigninOptions}>
            <View style={{ flexDirection: "row", alignItems: "center" }}>
              <Ionicons name="logo-tiktok" size={24} color="black" />
              <Text style={[styles.SigninOptionsText, { marginLeft: 10 }]}>
                TikTok
              </Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity style={styles.SigninOptions}>
            <View style={{ flexDirection: "row", alignItems: "center" }}>
              <FontAwesome6 name="x-twitter" size={24} color="black" />
              <Text style={[styles.SigninOptionsText, { marginLeft: 10 }]}>
                X
              </Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity style={styles.SigninOptions}>
            <View style={{ flexDirection: "row", alignItems: "center" }}>
              <Entypo name="linkedin-with-circle" size={24} color="black" />
              <Text style={[styles.SigninOptionsText, { marginLeft: 10 }]}>
                LinkedIn
              </Text>
            </View>
          </TouchableOpacity>

          <TouchableOpacity style={styles.SigninOptions}>
            <View style={{ flexDirection: "row", alignItems: "center" }}>
              <FontAwesome5 name="snapchat" size={24} color="black" />
              <Text style={[styles.SigninOptionsText, { marginLeft: 10 }]}>
                Snapchat
              </Text>
            </View>
          </TouchableOpacity>
        </View>
      </ScrollView>

      <View style={{ marginBottom: 40 }}>
        <Text style={{ textAlign: "center", color: "grey" }}>
          By continuing you have read and agreed to our{" "}
          <TouchableOpacity>
            <Text>Terms of Service</Text>
          </TouchableOpacity>{" "}
          and{" "}
          <TouchableOpacity>
            <Text>Privacy Policy</Text>
          </TouchableOpacity>
        </Text>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: "center",
    padding: 16,
    marginTop: 40,
    backgroundColor: "##f4f2f0",
  },
  title: {
    fontSize: 24,
    fontWeight: "bold",
    marginBottom: 16,
    textAlign: "center",
  },
  input: {
    height: 40,
    borderColor: "gray",
    borderWidth: 2,
    marginBottom: 12,
    paddingHorizontal: 8,
    borderRadius: 10,
    ...Platform.select({
      ios: {
        width: "90%",
      },
    }),
  },
  button: {
    backgroundColor: "#161726",
    borderRadius: 30,
    paddingVertical: 12,
    paddingHorizontal: 24,
    alignItems: "center",
    marginTop: 20,
    ...Platform.select({
      ios: {
        width: "90%",
      },
    }),
  },
  buttonText: {
    color: "white",
    fontWeight: "bold",
    fontSize: 16,
  },
  forgotPassword: {
    marginTop: 20,
    textAlign: "center",
    color: "skyblue",
  },
  alternativeLogin: {
    marginTop: 30,
    marginBottom: 10,
    textAlign: "center",
    color: "grey",
  },
  SigninOptions: {
    marginTop: 15,
    backgroundColor: "white",
    borderRadius: 30,
    paddingVertical: 10,
    paddingHorizontal: 24,
    borderWidth: 2,
    flex: 1,
    flexDirection: "row",
    justifyContent: "space-between",
    width: "90%",
  },
  SigninOptionsText: {
    fontWeight: "bold",
    fontSize: 16,
    color: "black",
  },
  login: {
    ...Platform.select({
      ios: {
        alignItems: "center",
        justifyContent: "center",
      },
    }),
  },
});
