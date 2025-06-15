import {
  View,
  Text,
  Image,
  ScrollView,
  TouchableOpacity,
  StyleSheet,
  StatusBar,
} from "react-native";
import {
  Ionicons,
  Entypo,
  MaterialIcons,
  FontAwesome5,
} from "@expo/vector-icons";

export default function AccountScreen() {
  return (
    <ScrollView style={styles.container}>
      {/* Header */}
      <View style={styles.header}>
        <View style={styles.userInfo}>
          <Image
            source={{ uri: "https://your-avatar-url" }}
            style={styles.avatar}
          />
          <View>
            <Text style={styles.username}>Michael_65v</Text>
            <Text style={styles.verification}>
              your email must be verified ✘
            </Text>
          </View>
        </View>
        <View style={styles.headerIcons}>
          <Text>🇬🇭</Text>
          <Ionicons name="settings-outline" size={24} color="#000" />
        </View>
      </View>

      {/* Membership */}
      <View style={styles.membership}>
        <Text>👑 DHmembership</Text>
        <Text style={styles.level}>Level: D0</Text>
      </View>

      {/* Quick Access */}
      <View style={styles.quickAccess}>
        {["My Favorites", "Viewed", "Purchased", "My Review"].map((item, i) => (
          <TouchableOpacity key={i}>
            <Text>{item}</Text>
          </TouchableOpacity>
        ))}
      </View>

      {/* Orders */}
      <View style={styles.section}>
        <Text style={styles.sectionTitle}>Orders</Text>
        <View style={styles.orderStatus}>
          {["To pay", "To ship", "Shipped", "To review", "Return/Refund"].map(
            (item, i) => (
              <TouchableOpacity key={i}>
                <Text>{item}</Text>
              </TouchableOpacity>
            )
          )}
        </View>
      </View>

      {/* My Benefits */}
      <View style={styles.section}>
        <Text style={styles.sectionTitle}>My Benefits</Text>
        <View style={styles.benefits}>
          {["My Coupon", "My Coins", "DHrefer", "My Affiliate"].map(
            (item, i) => (
              <TouchableOpacity key={i}>
                <Text>{item}</Text>
              </TouchableOpacity>
            )
          )}
        </View>
      </View>

      {/* Promo Banner */}
      <View style={styles.banner}>
        <Text>🛍 Influencers' Picks | Flash Deals | Max $30 Off</Text>
      </View>
      <View style={styles.banner}>
        <Text>💥 New Users Only - 50% OFF - Free Shipping</Text>
      </View>

      {/* More Features */}
      <View style={styles.section}>
        <Text style={styles.sectionTitle}>More Features</Text>
        <View style={styles.features}>
          {["My Inquiries", "Buying", "Payment", "Store", "Contact"].map(
            (item, i) => (
              <TouchableOpacity key={i}>
                <Text>{item}</Text>
              </TouchableOpacity>
            )
          )}
        </View>
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#fff",
    paddingTop: StatusBar.currentHeight,
  },
  header: {
    padding: 16,
    flexDirection: "row",
    justifyContent: "space-between",
    alignItems: "center",
  },
  userInfo: {
    flexDirection: "row",
    alignItems: "center",
  },
  avatar: {
    height: 40,
    width: 40,
    borderRadius: 20,
    marginRight: 10,
    backgroundColor: "#eee",
  },
  username: {
    fontWeight: "bold",
  },
  verification: {
    fontSize: 12,
    color: "gray",
  },
  membership: {
    flexDirection: "row",
    justifyContent: "space-between",
    padding: 10,
    backgroundColor: "#FFE680",
  },
  level: {
    fontWeight: "bold",
  },
  quickAccess: {
    flexDirection: "row",
    justifyContent: "space-around",
    paddingVertical: 16,
  },
  section: {
    padding: 16,
  },
  sectionTitle: {
    fontWeight: "bold",
    marginBottom: 10,
  },
  banner: {
    padding: 16,
    backgroundColor: "#f0f0f0",
    margin: 8,
    borderRadius: 10,
  },
  orderStatus: {
    flexDirection: "row",
    justifyContent: "space-around",
  },
  benefits: {
    flexDirection: "row",
    justifyContent: "space-around",
  },
  features: {
    flexDirection: "row",
    flexWrap: "wrap",
    justifyContent: "space-around",
  },
});
