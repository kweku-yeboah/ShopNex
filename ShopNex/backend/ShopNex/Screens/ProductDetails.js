import {
  StyleSheet,
  Text,
  View,
  Image,
  StatusBar,
  TouchableOpacity,
} from "react-native";
import React, { useState } from "react";
import { useRoute } from "@react-navigation/native";

const ProductDetails = () => {
  const imageUrl =
    "https://res.cloudinary.com/dlc5c1ycl/image/upload/v1710567613/vulb5bckiruhpzt2v8ec.png";

  const sizes = ["S", "M", "L", "XL"];

  const [selectedSize, setSelectedSize] = useState(null);

  const colorsArray = [
    "#91A1B0",
    "#B11D1D",
    "#1F44A3",
    "#9F632A",
    "#1D752B",
    "#000000",
  ];

  const [selectedColor, setSelectedColor] = useState(null);

  const route = useRoute();
  const item = route.params.item;

  return (
    <View style={styles.container}>
      <StatusBar barStyle="dark-content" backgroundColor="black" />
      <Image source={{ uri: item.image }} style={styles.coverImage} />
      <View style={styles.contentContainer}>
        <Text style={styles.title}>{item.title}</Text>

        <Text style={styles.price}>${item.price}</Text>
      </View>
      <Text style={[styles.title, styles.sizeText]}>Size</Text>
      <View style={styles.sizeContainer}>
        {sizes.map((size) => {
          const isSelected = selectedSize === size;

          return (
            <TouchableOpacity
              key={size}
              style={[
                styles.sizeValueContainer,
                isSelected && { backgroundColor: "#161726" },
              ]}
              onPress={() => setSelectedSize(size)}
            >
              <Text
                style={[
                  styles.sizeValueText,
                  isSelected && {
                    color: "white",
                    fontSize: 24,
                    fontWeight: "bold",
                  },
                ]}
              >
                {size}
              </Text>
            </TouchableOpacity>
          );
        })}
      </View>
      <Text style={[styles.colorTitle, styles.colorText]}>Colors</Text>
      <View style={styles.colorContainer}>
        {colorsArray.map((color, index) => (
          <TouchableOpacity
            style={[
              styles.circleBorder,
              selectedColor === color && {
                borderColor: color,
                borderWidth: 3,
              },
            ]}
            onPress={() => setSelectedColor(color)}
            key={index}
          >
            <View
              key={index}
              style={[styles.circle, { backgroundColor: color }]}
            />
          </TouchableOpacity>
        ))}
      </View>
      <TouchableOpacity style={styles.button}>
        <Text style={styles.buttonText}>Add to Cart</Text>
      </TouchableOpacity>
    </View>
  );
};

export default ProductDetails;

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#f0f0f0",
    marginTop: StatusBar.currentHeight,
  },
  coverImage: {
    width: "100%",
    height: 430,
    resizeMode: "cover",
  },
  contentContainer: {
    flexDirection: "row",
    justifyContent: "space-between",
    marginHorizontal: 20,
    marginVertical: 20,
  },
  title: {
    fontSize: 20,
    color: "#333",
    fontWeight: 500,
  },
  price: {
    fontSize: 18,
    color: "#000",
    fontWeight: 500,
  },
  sizeContainer: {
    flexDirection: "row",
    marginHorizontal: 20,
    justifyContent: "space-evenly",
  },
  sizeText: {
    marginHorizontal: 20,
  },
  sizeValueContainer: {
    height: 40,
    width: 40,

    backgroundColor: "#fff",
    justifyContent: "center",
    alignItems: "center",
    borderRadius: 22,
    marginHorizontal: 10,
    marginVertical: 10,
  },
  sizeValueText: {
    fontSize: 18,
    color: "#333",
    fontWeight: 500,
    fontWeight: 600,
  },

  colorText: {
    marginHorizontal: 20,
    marginTop: 10,
  },

  colorTitle: {
    fontSize: 20,
    color: "#333",
    fontWeight: 500,
  },

  circle: {
    height: 40,
    width: 40,
    borderRadius: 22,
    marginHorizontal: 10,
  },

  colorContainer: {
    flexDirection: "row",
    justifyContent: "space-evenly",
    marginHorizontal: 20,
    marginVertical: 10,
  },
  circleBorder: {
    height: 50,
    width: 50,
    borderRadius: 25,
    justifyContent: "center",
    alignItems: "center",
  },

  button: {
    backgroundColor: "#161726",
    height: 50,
    width: "90%",
    borderRadius: 25,
    justifyContent: "center",
    alignItems: "center",
    alignSelf: "center",
    marginTop: 20,
  },
  buttonText: {
    color: "white",
    fontSize: 18,
    fontWeight: "bold",
  },
});
