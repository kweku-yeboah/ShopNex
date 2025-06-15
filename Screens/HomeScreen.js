import{
     View, Text, StyleSheet, TouchableOpacity, TextInput, Button, SafeAreaView, ScrollView, StatusBar,
     FlatList, Platform
     } from 'react-native';
import AntDesign from '@expo/vector-icons/AntDesign';
import Category from '../components/Category';
import { useState } from 'react';
import ProductCard from '../components/ProductCard';
import data from '../src/data/data.json'


const categories= [ 'More To Love', 'Bags & Accessories', 'Shoes & Accessories', 'Pet Supplies']


export default function HomeScreen() {
   
      const [products, setProducts]= useState(data.products);
     const[selectedCategory, setSelectedCategory]= useState('More To Love');
     

     const handleLiked = (item) => {
          const newProducts = products.map((product) => {
               if (product.id === item.id) {
                   return {...product, isLiked:!product.isLiked};
               }
               return product;
          });
          setProducts(newProducts);
     }
     return(
        
         <SafeAreaView style={styles.container}>
           <StatusBar barStyle="dark-content" backgroundColor="black" />
           <View style={{justifyContent: 'center', alignItems: 'center', backgroundColor:'#161726', padding: 30,}}>
               <View style={styles.input}>
                    <AntDesign name="search1" size={24} color="black" style={{marginLeft: 10}}/>
                    <TextInput style={{fontSize: 18, alignItems:'center'}}placeholder='Search products'></TextInput>
               </View>
               </View>
               <View >
                   
               </View>
               <FlatList
               ListHeaderComponent={
                    <>
                    <FlatList
                   data={categories}
                   keyExtractor={(item)=> item}
                   renderItem={({item}) => (
                       <Category
                           item={item}
                           selectedCategory={selectedCategory}
                           setSelectedCategory={setSelectedCategory}
                       />
                   )}
                  
                   horizontal={true}
                   showsHorizontalScrollIndicator={false}
                   />
                    </>
                   }
                   data={products}
                   //keyExtractor={(item) => item.toString()}
                   renderItem={({item,index}) => <ProductCard item={item} handleLiked={handleLiked}/>}
                   numColumns={2}
                   showsVerticalScrollIndicator={false}
                   
               />
               {/* <View style={{flexDirection: 'row', justifyContent: 'space-evenly', flexWrap: 'wrap'   }}>
                    <ProductCard/>
                    <ProductCard/>
               </View> */}
          </SafeAreaView>
          
     )
}


const styles=StyleSheet.create({
     container: {
          flex: 1,
          backgroundColor: '#ecf0f1',
          paddingTop: StatusBar.currentHeight,
     },
     input: {
          
          flexDirection: 'row',
          alignItems: 'center',
          backgroundColor: 'white',
          borderRadius: 30,
          borderWidth: 2,
          width: '100%',
          elevation: 1,
        
          }
         })
     
