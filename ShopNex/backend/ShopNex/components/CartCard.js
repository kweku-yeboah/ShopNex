import { StyleSheet, Text, View, Image, StatusBar } from "react-native";
import React from "react";
import MaterialIcons from "@expo/vector-icons/MaterialIcons";

const CartCard = () => {
  const imageUrl =
    "https://res.cloudinary.com/dlc5c1ycl/image/upload/v1710567613/vulb5bckiruhpzt2v8ec.png";

  return (
    <View style={styles.container}>
      <StatusBar barStyle="dark-content" backgroundColor="black" />
      <Image source={{ uri: imageUrl }} style={styles.coverImage} />
      <View style={styles.cardContent}>
        <Text>Jacket Jeans</Text>
        <Text>$49.99</Text>
      </View>
      <Text>CartCard</Text>
      <MaterialIcons name="delete" size={24} color="#000" />
    </View>
  );
};

export default CartCard;

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#f0f0f0",
    marginTop: StatusBar.currentHeight,
    flexDirection: "row",
  },
  coverImage: {
    height: 125,
    width: "25%",
    marginVertical: 10,
  },
  cardContent: {
    flex: 1,
  },
});
