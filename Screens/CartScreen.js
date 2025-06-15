import { StyleSheet, Text, View } from "react-native";
import React from "react";
import CartCard from "../components/CartCard";

const CartScreen = () => {
  return (
    <View style={styles.container}>
      <CartCard />
    </View>
  );
};

export default CartScreen;

const styles = StyleSheet.create({
  container: {
    flex: 1,
  },
});
