import { StyleSheet, Text, View,Image,TouchableOpacity  } from 'react-native'
import React, { useState } from 'react'
import { AntDesign } from '@expo/vector-icons'
import { useNavigation } from '@react-navigation/native';

const ProductCard = ({item,handleLiked}) => {
  const navigation = useNavigation();

  return (
    <TouchableOpacity onPress={() => navigation.navigate('Product_Details', { item })} style={styles.container}>

     <View >
      <Image source={{uri: item.image}} style={styles.coverImage}/>
      <Text style={[styles.title, {flexWrap: 'wrap'}]}>
        {item.title.length > 30 ? item.title.slice(0, 30) + '...' : item.title}
      </Text>
      <Text style={styles.price}>${item.price}</Text>
      
      
      <View style={styles.likeContainer}>
        <TouchableOpacity onPress={() => handleLiked(item)}>
          {
            item.isLiked ? (
              <AntDesign name={"heart"} size={20} color="black" />
            ) : (
              <AntDesign name={"hearto"} size={20} color="black" />
            )}
          
        </TouchableOpacity>
      </View>
      </View> 
    </TouchableOpacity>

  )
}

export default ProductCard

const styles = StyleSheet.create({
  container: {
    flex: 1,
    flexDirection: 'row',
    justifyContent: 'space-evenly',
    marginTop: 10,
  },
  coverImage: {
    width: 190,
    height: 250,
    borderTopLeftRadius: 20,
    borderTopRightRadius: 20,
    resizeMode: 'cover',
    justifyContent: 'space-between'
  },
  title: {
    fontSize: 15,
    fontWeight: 'light',
    width: 190,
    padding: 10,
    backgroundColor: 'white',
   

  },
  price: {
    fontSize: 18,
    fontWeight: 'bold',
    backgroundColor: 'white',
    color: 'black',
    paddingLeft: 10,
    paddingBottom:10,
    
    borderBottomLeftRadius: 20,
    borderBottomRightRadius: 20,
  },
 likeContainer: {
  backgroundColor: 'white',
  width: 34,
  height: 34,
  borderRadius: 17,
  alignItems: 'center',
  justifyContent: 'center',
  position: 'absolute',
  top: 7,
  right: 7
 }
})