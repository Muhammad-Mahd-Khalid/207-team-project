package InterfaceAdapters.Sellers.EstimateNetProfit;

import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitOutputBoundary;
import UseCases.Sellers.EstimateNetProfit.EstimateNetProfitOutputData;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Presenter for formatting the estimated net profit results for the view. */
public class EstimateNetProfitPresenter implements EstimateNetProfitOutputBoundary {

  private final NumberFormat currencyFormat;
  private final NumberFormat percentFormat;

  private String ebayFee;
  private String totalSellingCost;
  private String netProfit;
  private String profitMargin;
  private String lowestMarketPrice;
  private String highestMarketPrice;
  private String averageMarketPrice;
  private String numberOfListings;
  private boolean hasMarketData;

  private List<String[]> priceScenarios;

  /** Creates a presenter using US dollar formatting. */
  public EstimateNetProfitPresenter() {

    // Formats monetary values as USD because the use case uses the eBay US marketplace.
    currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
    percentFormat = NumberFormat.getNumberInstance(Locale.US);
    percentFormat.setMinimumFractionDigits(2);
    percentFormat.setMaximumFractionDigits(2);

    clear();
  }

  /**
   * Formats the output data into values that can be displayed by the view.
   *
   * @param outputData the calculated output data
   */
  @Override
  public void present(EstimateNetProfitOutputData outputData) {
    if (outputData == null) {
      throw new IllegalArgumentException("Output data cannot be null.");
    }

    ebayFee = formatCurrency(outputData.getEbayFee());
    totalSellingCost = formatCurrency(outputData.getTotalSellingCost());
    netProfit = formatCurrency(outputData.getNetProfit());
    profitMargin = percentFormat.format(outputData.getProfitMargin()) + "%";

    hasMarketData = outputData.getNumberOfListings() > 0;
    numberOfListings = Integer.toString(outputData.getNumberOfListings());

    if (hasMarketData) {
      lowestMarketPrice = formatCurrency(outputData.getLowestMarketPrice());
      highestMarketPrice = formatCurrency(outputData.getHighestMarketPrice());
      averageMarketPrice = formatCurrency(outputData.getAverageMarketPrice());
    } else {
      lowestMarketPrice = "N/A";
      highestMarketPrice = "N/A";
      averageMarketPrice = "N/A";
    }

    priceScenarios = new ArrayList<>();

    for (EstimateNetProfitOutputData.PriceScenario scenario : outputData.getPriceScenarios()) {

      String[] formattedScenario = {
        formatCurrency(scenario.getSellingPrice()),
        formatCurrency(scenario.getEbayFee()),
        formatCurrency(scenario.getTotalSellingCost()),
        formatCurrency(scenario.getNetProfit()),
        percentFormat.format(scenario.getProfitMargin()) + "%"
      };

      priceScenarios.add(formattedScenario);
    }
  }

  private String formatCurrency(double amount) {
    return currencyFormat.format(amount);
  }

  /** Returns the formatted eBay fee. */
  public String getEbayFee() {
    return ebayFee;
  }

  /** Returns the formatted total selling cost. */
  public String getTotalSellingCost() {
    return totalSellingCost;
  }

  /** Returns the formatted net profit. */
  public String getNetProfit() {
    return netProfit;
  }

  /** Returns the formatted profit margin. */
  public String getProfitMargin() {
    return profitMargin;
  }

  /** Returns the formatted lowest market price. */
  public String getLowestMarketPrice() {
    return lowestMarketPrice;
  }

  /** Returns the formatted highest market price. */
  public String getHighestMarketPrice() {
    return highestMarketPrice;
  }

  /** Returns the formatted average market price. */
  public String getAverageMarketPrice() {
    return averageMarketPrice;
  }

  /** Returns the number of market listings as display text. */
  public String getNumberOfListings() {
    return numberOfListings;
  }

  /** Returns whether market listing data was found. */
  public boolean hasMarketData() {
    return hasMarketData;
  }

  /** Returns the formatted price scenario results. */
  public List<String[]> getPriceScenarios() {
    return new ArrayList<>(priceScenarios);
  }

  private void clear() {
    ebayFee = "";
    totalSellingCost = "";
    netProfit = "";
    profitMargin = "";
    lowestMarketPrice = "N/A";
    highestMarketPrice = "N/A";
    averageMarketPrice = "N/A";
    numberOfListings = "0";
    hasMarketData = false;
    priceScenarios = new ArrayList<>();
  }
}
