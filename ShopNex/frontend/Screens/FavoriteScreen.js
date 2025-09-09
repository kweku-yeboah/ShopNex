import React from 'react';
import { ScrollView, View, Text, StyleSheet } from 'react-native';

export default function HorizontalScrollExample() {
  return (
    <ScrollView 
      horizontal={true} 
      showsHorizontalScrollIndicator
      style={styles.scrollView}
    >
      {[...Array(10).keys()].map((item) => (
        <View key={item} style={styles.box}>
          <Text style={styles.text}>Item {item + 1}</Text>
        </View>
      ))}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  scrollView: {
    marginTop: 50,
  },
  box: {
    width: 120,
    height: 120,
    backgroundColor: '#4a90e2',
    marginHorizontal: 10,
    justifyContent: 'center',
    alignItems: 'center',
    borderRadius: 8,
  },
  text: {
    color: '#fff',
    fontSize: 18,
  },
});
