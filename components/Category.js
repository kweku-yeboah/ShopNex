import { StyleSheet, Text, TouchableOpacity, View } from 'react-native'
import React from 'react'

const Category = ({item, selectedCategory,setSelectedCategory}) => {
  return (
     <View style={{alignItems: 'center', justifyContent: 'center'}}>
    <TouchableOpacity onPress={() => setSelectedCategory(item)}>
      <Text 
      style={[styles.categoryText,
       selectedCategory===item && {color: 'white', 
       backgroundColor:'#161726', padding: 12, fontSize: 16,}]}>{item}</Text>
    </TouchableOpacity>
    </View>
  )
}

export default Category

const styles = StyleSheet.create({
categoryText: {
     fontSize: 14,
     fontWeight: '600',
     color: 'black',
     backgroundColor: '#d0d3d4',
     padding: 10,
     textAlign: 'center',
     borderRadius: 16,
     marginHorizontal: 8,
     marginTop: 10,
     paddingHorizontal: 20,
    
}
})