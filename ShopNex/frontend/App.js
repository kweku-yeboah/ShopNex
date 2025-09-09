import { NavigationContainer } from "@react-navigation/native";
import { StyleSheet } from "react-native";
import { createNativeStackNavigator } from "@react-navigation/native-stack";
import LoginScreen from "./Screens/LoginScreen";
import myAccountPage from "./Screens/myAccountPage";
import { createBottomTabNavigator } from "@react-navigation/bottom-tabs";
import {
  Ionicons,
  FontAwesome,
  MaterialIcons,
  AntDesign,
} from "@expo/vector-icons";
import HomeScreen from "./Screens/HomeScreen";

import HorizontalScrollExample from "./Screens/FavoriteScreen";
import ProductDetails from "./Screens/ProductDetails";
import CartScreen from "./Screens/CartScreen";

//const Stack= createNativeStackNavigator();
const Tab = createBottomTabNavigator();
const Stack = createNativeStackNavigator();
const MyHomestack = () => {
  return (
    <Stack.Navigator
      screenOptions={{
        headerShown: false,
        animation: "slide_from_bottom",
      }}
    >
      <Stack.Screen name="Home" component={HomeScreen} />
      <Stack.Screen name="Product_Details" component={ProductDetails} />
    </Stack.Navigator>
  );
};

export default function App() {
  return (
    <NavigationContainer>
      <Tab.Navigator
        screenOptions={({ route }) => ({
          tabBarIcon: ({ color, size }) => {
            switch (route.name) {
              case "Home":
                return <FontAwesome name="home" size={size} color={color} />;
              case "Cart":
                return (
                  <Ionicons name="cart-outline" size={size} color={color} />
                );
              case "Favorites":
                return (
                  <Ionicons name="heart-outline" size={size} color={color} />
                );
              case "Message":
                return <AntDesign name="message1" size={size} color={color} />;
              case "Account":
                return (
                  <MaterialIcons
                    name="person-outline"
                    size={size}
                    color={color}
                  />
                );
              default:
                return null;
            }
          },
          tabBarActiveTintColor: "##161726",
          tabBarInactiveTintColor: "gray",
          headerShown: false,
          tabBarActiveTintColor: "#161726",
        })}
      >
        <Tab.Screen
          name="Home stack"
          component={MyHomestack}
          options={{
            tabBarLabel: "Home",
            tabBarIcon: ({ color, size }) => (
              <FontAwesome name="home" size={size} color={color} />
            ),
          }}
        />
        <Tab.Screen name="Favorites" component={HorizontalScrollExample} />
        <Tab.Screen name="Message" component={LoginScreen} />
        <Tab.Screen name="Cart" component={CartScreen} />
        <Tab.Screen name="Account" component={myAccountPage} />
      </Tab.Navigator>
    </NavigationContainer>
  );
}

const styles = StyleSheet.create({});
